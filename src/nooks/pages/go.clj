(ns nooks.pages.go
  "Short campaign links: /go/<slug>/ forwards to a page with
  ?campaign=…&ref=… attached (docs/analytics.md § Campaigns).

  Why a page and not just a tagged URL: LinkedIn (and maybe others) builds
  the link card from og:url, the page's untagged address, so a click on the
  card lost the tag (Jordan, 2026-12-01). Here the tag is in the path, and
  this page's own og:url is /go/<slug>/, so the card leads back through it.
  site.js doesn't count the hop, and counts the next page as a landing.

  The pages are noindex, English only (no /pt-br/ twin), and listed in
  :go/links in data/site.edn."
  (:require [clojure.string :as str]
            [nooks.layout :as layout]))

(defn- enc [s] (java.net.URLEncoder/encode (str s) "UTF-8"))

(defn entries
  "{:slug :to :ref :title} for each :go/links entry. A value is a target
  path (ref = the slug) or a map {:to … :ref … :title …}. Slugs and refs
  become a path and a query value, so anything but [a-z0-9-] is a build error."
  [site]
  ;; vec: validate now, not whenever something happens to walk a lazy seq.
  (vec
   (for [[slug v] (sort-by key (:go/links site))
        :let [{:keys [to ref title]} (if (string? v) {:to v} v)
              ref (or ref slug)]]
    (do (doseq [[k s] {:slug slug :ref ref}]
          (when-not (re-matches #"[a-z0-9][a-z0-9-]*" (str s))
            (throw (ex-info (str ":go/links " k " must match [a-z0-9-]+: " (pr-str s)) {k s}))))
        (when-not (and (string? to) (str/starts-with? to "/"))
          (throw (ex-info (str ":go/links target must be a site path starting with /: " (pr-str to)) {:slug slug :to to})))
        {:slug slug :to to :ref ref :title title}))))

(defn path [slug] (str "/go/" slug "/"))

(defn target-href
  "Where /go/<slug>/ forwards: the target, tagged with the campaign and ref."
  [ctx {:keys [to ref]}]
  (let [campaign (get-in ctx [:data :site :go/campaign])]
    (str (layout/href ctx to) "?"
         (when campaign (str "campaign=" (enc campaign) "&"))
         "ref=" (enc ref))))

(defn page
  "The forwarding page. No new words: the link reads as the target's title,
  or the site's home title."
  [ctx entry]
  (let [site   (get-in ctx [:data :site])
        target (target-href ctx entry)
        title  (or (:title entry) (layout/share-text (:share/home-title site)) (:site/name site))]
    {:title title
     :head  (list [:meta {:name "robots" :content "noindex"}]
                  [:meta {:http-equiv "refresh" :content (str "0; url=" target)}])
     :main  [:section.panel
             [:p [:a.pill {:href target} title]]]}))
