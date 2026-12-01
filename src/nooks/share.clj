(ns nooks.share
  "The link-preview card (og:image) and the share text in site.edn.

  Slack, LinkedIn, Bluesky and X build a link's preview from og:/twitter:
  <meta> tags. Most of them don't render SVG, so the card is a PNG: an HTML
  page made from the site's own CSS, fonts, sign and icons, screenshotted by
  headless Chrome at 1200×630 (the size those services crop to). `bb
  share:image` regenerates it; the PNG is committed, so a build needs no
  browser.

  Share text in site.edn follows the i18n convention: a plain string is
  Jordan's final copy, a {:draft \"…\"} map is a placeholder. Drafts still
  render (so a preview can be checked), and `bb check` fails while any is
  left (check-share-copy)."
  (:require [babashka.fs :as fs]
            [babashka.http-client :as http]
            [babashka.http-client.websocket :as ws]
            [babashka.process :as p]
            [cheshire.core :as json]
            [clojure.string :as str]
            [hiccup2.core :as h]
            [nooks.data :as data]
            [nooks.i18n :as i18n]
            [nooks.layout :as layout]))

(def width 1200)
(def height 630)

(def text-keys
  "site.edn keys whose values are share copy (final string or {:draft …}).
  Rendered by layout/share-meta and the blog's base template."
  [:share/description :share/image-alt :share/home-title])

(defn drafts
  "The share keys in `site` that still hold a {:draft …} placeholder."
  [site]
  (filter #(i18n/draft? (get site %)) text-keys))

;; ---- The card --------------------------------------------------------------

(defn- card-html
  "The card page. Not part of the site (it's never deployed), so the inline
  <style> the site's CSP forbids is fine here."
  [site css-href]
  (str
   "<!doctype html>\n"
   (h/html
    [:html {:lang "en"}
     [:head
      [:meta {:charset "utf-8"}]
      [:link {:rel "stylesheet" :href css-href}]
      [:style (h/raw (str "html,body.np{width:" width "px;height:" height "px;overflow:hidden;padding:0}"
                          "body.np{display:flex;flex-direction:column;justify-content:center;align-items:center;gap:34px}"
                          ".signpost{padding:0}.ropes{gap:420px;height:34px}.ropes span{width:7px}"
                          ".sign{padding:20px 64px 24px;border-width:6px;border-radius:28px}"
                          ".sign .name{font-size:92px}.sign .tagline{font-size:30px;margin-top:10px}"
                          ".dialog{margin:0;width:1100px;padding:34px 48px;border-width:5px;border-radius:40px}"
                          ".dialog .line1{font-size:40px;max-width:none;white-space:nowrap}"
                          ".url{margin:16px 0 0;font:600 26px/1 var(--mono);color:var(--wood-dark)}"))]]
     [:body.np
      layout/sprite
      [:header.signpost
       [:div.ropes {:aria-hidden "true"} [:span] [:span]]
       [:div.sign
        [:span.name (:site/name site)]
        [:span.tagline (:site/tagline site)
         (when-let [e (:site/tagline-emoji site)] (list " " [:span.emoji e]))]]]
      [:div.dialog
       [:p.line1 (:site/positioning site)
        (when-let [ids (seq (:site/positioning-icons site))]
          (list " " [:span.ptools (for [id ids] (layout/icon (name id)))]))]
       [:p.url (str/replace (:site/url site) #"^https://" "")]]]])))

(defn- chrome []
  (or (System/getenv "CHROME")
      (first (filter fs/exists? ["/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"]))
      (some #(some-> (fs/which %) str) ["google-chrome" "google-chrome-stable" "chromium" "chromium-browser"])
      (throw (ex-info "No Chrome found. Set CHROME to a Chrome or Chromium binary." {}))))

;; ---- Chrome over the DevTools protocol (as in test:browser) ----------------

(defn- free-port []
  (with-open [s (java.net.ServerSocket. 0)] (.getLocalPort s)))

(defn- wait-for [f what]
  (loop [n 0]
    (or (try (f) (catch Exception _ nil))
        (if (< n 150)
          (do (Thread/sleep 100) (recur (inc n)))
          (throw (ex-info (str "Timed out waiting for " what) {}))))))

(defn- cdp
  "A call fn on a new tab. Replies can arrive in WebSocket fragments (a
  screenshot always does), so only whole messages are parsed."
  [port]
  (let [tab     (wait-for #(-> (http/put (str "http://127.0.0.1:" port "/json/new?about:blank"))
                               :body (json/parse-string true))
                          "Chrome's debugging port")
        ids     (atom 0)
        pending (atom {})
        buf     (StringBuilder.)
        conn    (ws/websocket
                 {:uri (:webSocketDebuggerUrl tab)
                  :on-message (fn [_ data last?]
                                (.append buf (str data))
                                (when last?
                                  (let [m (json/parse-string (str buf) true)]
                                    (.setLength buf 0)
                                    (when-let [pr (and (:id m) (get @pending (:id m)))]
                                      (deliver pr m)))))})]
    (fn call [method & [params]]
      (let [id (swap! ids inc), pr (promise)]
        (swap! pending assoc id pr)
        (ws/send! conn (json/generate-string {:id id :method method :params (or params {})}))
        (let [r (deref pr 20000 ::timeout)]
          (when (= r ::timeout) (throw (ex-info (str "CDP timeout: " method) {})))
          (when-let [e (:error r)] (throw (ex-info (str method ": " (:message e)) e)))
          (:result r))))))

(defn- js [call expr]
  (get-in (call "Runtime.evaluate" {:expression expr :returnByValue true :awaitPromise true})
          [:result :value]))

(defn render-image!
  "Write assets/share/card.png from the current site.edn."
  []
  (let [site    (:site (data/load-all))
        dir     (fs/absolutize (fs/path ".work" "share"))
        page    (fs/path dir "card.html")
        out     (fs/absolutize (fs/path "assets" (subs layout/share-image-path (count "/assets/"))))
        url     #(str "file://" (fs/absolutize %))
        port    (free-port)
        ;; A throwaway profile: headless Chrome on the default profile collides
        ;; with a running Chrome ("Mach rendezvous failed").
        profile (str (fs/create-temp-dir {:prefix "nooks-share-"}))
        proc    (do (fs/create-dirs dir)
                    (fs/create-dirs (fs/parent out))
                    (spit (str page) (card-html site (url "assets/css/site.css")))
                    (p/process [(chrome) "--headless=new" "--disable-gpu" "--hide-scrollbars" "--no-first-run"
                                "--no-default-browser-check" (str "--user-data-dir=" profile)
                                (str "--remote-debugging-port=" port) "about:blank"]
                               {:out :discard :err :discard}))]
    (try
      (let [call (cdp port)]
        (call "Page.enable")
        (call "Emulation.setDeviceMetricsOverride" {:width width :height height :deviceScaleFactor 1 :mobile false})
        (call "Page.navigate" {:url (url page)})
        (wait-for #(= "complete" (js call "document.readyState")) "the card page")
        ;; The self-hosted fonts must be in before the shot, or it's a fallback face.
        (js call "document.fonts.ready.then(() => document.fonts.size)")
        (let [{:keys [data]} (call "Page.captureScreenshot"
                                   {:format "png" :clip {:x 0 :y 0 :width width :height height :scale 1}})]
          (fs/write-bytes out (.decode (java.util.Base64/getDecoder) ^String data))))
      (finally
        (p/destroy-tree proc)
        (try (fs/delete-tree profile) (catch Exception _ nil))))
    (println "wrote" (str (fs/relativize (fs/absolutize ".") out)))))
