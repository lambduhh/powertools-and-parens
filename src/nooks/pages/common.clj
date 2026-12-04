(ns nooks.pages.common
  "Components shared by several pages."
  (:require [nooks.i18n :as i18n :refer [t]]
            [nooks.layout :as layout]))

(defn chip [lang status]
  [:span {:class (str "chip " (name status))} (t lang (keyword "chip" (name status)))])

;; ---- REPL-as-data readout --------------------------------------------------

(defn- edn-hiccup
  "Clojure data as coloured hiccup: strings green, the rest plain. Maps print
  one entry per line, like the REPL does for small maps."
  [x indent]
  (cond
    (string? x) [:span.s (pr-str x)]
    (map? x)
    (let [pad (apply str (repeat (inc indent) " "))
          w   (apply max 0 (map (comp count str key) x))]
      (list "{"
            (interpose
             (str "\n" pad)
             (for [[k v] x
                   :let [ks (str k)]]
               (list ks (apply str (repeat (- (inc w) (count ks)) " "))
                     (edn-hiccup v (+ indent 1 w 1)))))
            "}"))
    :else (pr-str x)))

(defn readout
  "A black data panel: `user=> (form)` then the value."
  [label form value]
  [:div.clip {:role "group" :aria-label label}
   [:span.p "user=>"] " " form "\n" (edn-hiccup value 0)])

(defn stub-page
  "A simple page: crumbs, a heading, an optional line, extra content, the primary button."
  [ctx route body-key & extra]
  (let [lang (:lang ctx)]
    {:route route
     :title (i18n/t-str lang (keyword "route" (name route)))
     :main  (list
             (layout/crumbs ctx (t lang (keyword "route" (name route))))
             [:section.panel
              [:h1 (layout/emoji route) (t lang (keyword "route" (name route)))]
              (when body-key [:p (t lang body-key)])
              extra
              (layout/primary-button ctx)])}))
