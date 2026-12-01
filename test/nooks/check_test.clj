(ns nooks.check-test
  "Each bb check rule must catch a violation. A regex that never matches would
  otherwise pass every page silently."
  (:require [babashka.fs :as fs]
            [clojure.test :refer [deftest is testing]]
            [nooks.check]
            [nooks.denylist]
            [nooks.layout]))

(defn run [chk html & [ctx]] (seq ((deref chk) (merge {:site {:template/public? false}} ctx) html)))

(deftest primary-button
  (is (run #'nooks.check/check-primary "<p>none</p>"))
  (is (run #'nooks.check/check-primary "<a class=\"pill\">a</a><a class=\"x pill\">b</a>"))
  (is (nil? (run #'nooks.check/check-primary "<a class=\"pill\" href=\"/\">a</a><span class=\"pill-note\">n</span>"))))

(deftest external-loads
  (is (run #'nooks.check/check-external-loads "<script src=\"https://cdn.example/x.js\"></script>"))
  (is (run #'nooks.check/check-external-loads "<link rel=\"stylesheet\" href=\"//fonts.example/css\">"))
  (is (run #'nooks.check/check-external-loads "<img src=\"https://i.example/a.png\" alt=\"\">"))
  (is (run #'nooks.check/check-external-loads "<p style=\"color:red\">x</p>") "inline style")
  (is (run #'nooks.check/check-external-loads "<script>alert(1)</script>") "inline script")
  (is (nil? (run #'nooks.check/check-external-loads
                 "<script src=\"/n/a.js\"></script><a href=\"https://clojurians.net\">x</a><link rel=\"alternate\" href=\"https://x.example/atom.xml\">"))))

(deftest csp-origins
  (let [page #(str "<meta http-equiv=\"Content-Security-Policy\" content=\"" % "\">")]
    (is (run #'nooks.check/check-csp-origins "<p>no policy</p>"))
    (is (run #'nooks.check/check-csp-origins "<meta content=\"img-src https://t.example\" http-equiv=\"Content-Security-Policy\">")
        "content= before http-equiv=, as hiccup prints it")
    (is (run #'nooks.check/check-csp-origins (page "connect-src 'self' https://tracker.example")))
    (is (run #'nooks.check/check-csp-origins (page "connect-src 'self' https://pt.goatcounter.com"))
        "a GoatCounter origin with analytics off")
    (is (nil? (run #'nooks.check/check-csp-origins
                   (page "connect-src 'self' https://pt.goatcounter.com; frame-src https://www.youtube-nocookie.com")
                   {:site {:analytics/goatcounter "pt"}})))))

(deftest analytics-code
  (is (= "https://pt-x.goatcounter.com" (nooks.layout/analytics-origin {:analytics/goatcounter "pt-x"})))
  (is (nil? (nooks.layout/analytics-origin {})))
  (is (thrown? clojure.lang.ExceptionInfo
               (nooks.layout/analytics-origin {:analytics/goatcounter "x.evil.example; script-src *"}))))

(deftest template-gate
  (is (run #'nooks.check/check-template-gate "<a href=\"https://github.com/lambduhh/clojure-template-aoc\">t</a>"))
  (is (nil? (run #'nooks.check/check-template-gate "<a href=\"https://github.com/lambduhh/clojure-template-aoc\">t</a>"
                 {:site {:template/public? true}}))))

(deftest template-counted
  (let [site {:site {:template/url "https://github.com/lambduhh/clojure-template-aoc"}}
        chk  #'nooks.check/check-template-counted]
    (is (run chk "<a href=\"https://github.com/lambduhh/clojure-template-aoc\">t</a>" site))
    (is (run chk "<a class=\"x\" href=\"https://github.com/lambduhh/clojure-template-aoc/\">t</a>" site)
        "trailing slash is still the front page")
    (is (nil? (run chk "<a href=\"https://github.com/lambduhh/clojure-template-aoc\" data-count=\"template\">t</a>" site)))
    (is (nil? (run chk "<a data-count=\"template\" href=\"https://github.com/lambduhh/clojure-template-aoc\">t</a>" site))
        "attribute order doesn't matter")
    (is (nil? (run chk "<a href=\"https://github.com/lambduhh/clojure-template-aoc/blob/abc/deps.edn\">f</a>" site))
        "a file in the repo is an out: event, not the template CTA")
    (is (nil? (run chk "<!-- <a href=\"https://github.com/lambduhh/clojure-template-aoc\">t</a> -->" site))
        "links in comments aren't followable")))

(deftest guests
  (is (run #'nooks.check/check-guests "<p>With Ada Lovelace</p>" {:unconfirmed ["Ada Lovelace"]}))
  (is (nil? (run #'nooks.check/check-guests "<p>To be announced</p>" {:unconfirmed ["Ada Lovelace"]}))))

(deftest unannounced-sessions
  (is (run #'nooks.check/check-unannounced "<b>Session 03 · Demo</b>" {:unannounced ["Session 03 · Demo"]}))
  (is (nil? (run #'nooks.check/check-unannounced "<span>Session 03: details to be announced</span>"
                 {:unannounced ["Session 03 · Demo"]}))))

(deftest forbidden-words
  (is (run #'nooks.check/check-forbidden-words "<h2 id=\"x\">A <em>fast</em> language</h2>"))
  (is (run #'nooks.check/check-forbidden-words "<span class=\"chip open\">Immutable</span>"))
  (is (nil? (run #'nooks.check/check-forbidden-words "<h2>Breakfast</h2><p>fast</p>")) "whole words, headings only"))

;; A stand-in name ("acme"), hashed like the real deny-list, so the test
;; exercises the matcher without the repo spelling the real name.
(def acme [{:len 4 :sha256 "822b33ad87c148a0a20a5ba7cd5ebcaa68d36a18e7aad165554903f52ca82757"}])

(deftest no-employer
  (is (run #'nooks.check/check-no-employer "<p>An engineer at ACME</p>" {:names acme}))
  (is (run #'nooks.check/check-no-employer "<a href=\"https://acme.example\">x</a>" {:names acme}) "attributes too")
  (is (run #'nooks.check/check-no-employer "<p>Acmeville</p>" {:names acme}) "inside a longer word")
  (is (nil? (run #'nooks.check/check-no-employer "<p>Software Engineer, Clojure Team</p>" {:names acme})))
  (is (nil? (run #'nooks.check/check-no-employer "<p>Software Engineer, Clojure Team</p>")) "the real list")
  (is (seq nooks.denylist/names) "the real list isn't empty"))

(deftest internal-tool-links
  (is (run #'nooks.check/check-internal-links "<a href=\"https://acme.atlassian.net/wiki/x\">w</a>"))
  (is (run #'nooks.check/check-internal-links "<a href=\"https://docs.google.com/document/d/x\">d</a>"))
  (is (run #'nooks.check/check-internal-links "<a href=\"https://acme.slack.com/archives/C1\">c</a>"))
  (is (nil? (run #'nooks.check/check-internal-links "<a href=\"https://clojurians.slack.com/archives/C1\">c</a>")) "Clojurians is public")
  (is (nil? (run #'nooks.check/check-internal-links "<a href=\"https://clojurians.net\">j</a>"))))

(deftest img-and-svg
  (is (run #'nooks.check/check-img-svg "<img src=\"/a.png\">"))
  (is (run #'nooks.check/check-img-svg "<svg><use href=\"#t\"></use></svg>"))
  (is (nil? (run #'nooks.check/check-img-svg "<img src=\"/a.png\" alt=\"\"><svg aria-hidden=\"true\"></svg>"))))

(deftest internal-links
  (let [out (str (fs/create-temp-dir))]
    (fs/create-dirs (fs/path out "start"))
    (spit (str (fs/path out "start" "index.html")) "x")
    (let [ctx {:base "/n" :out-dir out :file (str (fs/path out "index.html"))}]
      (is (nil? (run #'nooks.check/check-links "<a href=\"/n/start/\">s</a><a href=\"start/#x\">s</a><a href=\"#top\">t</a>" ctx)))
      (is (run #'nooks.check/check-links "<a href=\"/n/nope/\">x</a>" ctx))
      (is (run #'nooks.check/check-links "<a href=\"/start/\">x</a>" ctx) "missing base path")
      (is (run #'nooks.check/check-links "<meta http-equiv=\"refresh\" content=\"0; url=/n/gone/\">" ctx)))
    (fs/delete-tree out)))

(deftest anchors
  (is (run #'nooks.check/check-anchors "<a href=\"#2.-schedule\">2</a><h2 id=\"2.-timetable\">2. Timetable</h2>"))
  (is (nil? (run #'nooks.check/check-anchors "<a href=\"#main\">skip</a><main id=\"main\"></main><svg aria-hidden=\"true\"><use href=\"#t-map\"></use></svg>")) "svg <use> isn't a link")
  (is (nil? (run #'nooks.check/check-anchors "<!-- cite with <a href=\"#ref-aoc\">[AOC]</a> --><p>x</p>")) "a link inside an HTML comment isn't a link"))

(deftest links-in-comments
  (let [out (str (fs/create-temp-dir))
        ctx {:base "/n" :out-dir out :file (str (fs/path out "index.html"))}]
    (is (run #'nooks.check/check-links "<a href=\"/n/nope/\">x</a>" ctx) "the same link outside a comment fails")
    (is (nil? (run #'nooks.check/check-links "<!-- <a href=\"/n/nope/\">x</a> -->" ctx)) "a link inside an HTML comment isn't a link")))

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
