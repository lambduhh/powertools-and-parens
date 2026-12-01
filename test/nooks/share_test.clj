(ns nooks.share-test
  "Link previews: the share-copy and card checks must catch a violation, and
  the og:/twitter: tags must carry absolute URLs."
  (:require [babashka.fs :as fs]
            [clojure.test :refer [deftest is]]
            [hiccup2.core]
            [nooks.check]
            [nooks.layout]))

(deftest share-copy
  (let [chk #'nooks.check/check-share-copy]
    (is (= 2 (count (chk {:share/description {:draft "x"} :share/home-title {:draft "y"} :share/image-alt "final"}))))
    (is (empty? (chk {:share/description "a" :share/home-title "b" :share/image-alt "c"})) "final strings pass")
    (is (empty? (chk {})) "unset keys aren't drafts")))

(deftest share-image
  (let [chk #'nooks.check/check-share-image
        tmp (str (fs/create-temp-file {:suffix ".png"}))]
    (is (empty? (chk "assets/share/card.png")) "the committed card is 1200×630")
    (is (seq (chk "assets/share/nope.png")) "missing")
    (spit tmp "not a png")
    (is (seq (chk tmp)) "not a PNG")
    (is (= [1200 630] (#'nooks.check/png-size "assets/share/card.png")))))

(deftest share-meta-tags
  (let [html (str (hiccup2.core/html (nooks.layout/share-meta {:site/url "https://x.example/pp" :site/name "PP"
                                                               :share/image-alt {:draft "alt"}}
                                                              {:title "T" :description "D" :path "/start/"})))]
    (is (re-find #"content=\"https://x.example/pp/assets/share/card.png\" property=\"og:image\"" html) "absolute image URL")
    (is (re-find #"content=\"https://x.example/pp/start/\" property=\"og:url\"" html))
    (is (re-find #"content=\"alt\" property=\"og:image:alt\"" html) "a draft still renders, for previewing")
    (is (re-find #"content=\"summary_large_image\" name=\"twitter:card\"" html))))
