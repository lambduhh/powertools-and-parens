(ns nooks.go-test
  "Campaign short links: config is checked, and the redirect target carries
  the campaign and ref."
  (:require [clojure.test :refer [deftest is testing]]
            [nooks.pages.go :as go]))

(def ctx {:data {:site {:site/base-path "/pp" :go/campaign "aoc26"}}})

(deftest entries
  (testing "a string value is the target; the slug is the ref"
    (is (= [{:slug "li" :to "/" :ref "li" :title nil}] (go/entries {:go/links {"li" "/"}}))))
  (testing "a map can set the ref and title"
    (is (= "li" (:ref (first (go/entries {:go/links {"li-blog" {:to "/blog/a.html" :ref "li"}}}))))))
  (testing "slugs, refs and targets are checked"
    (is (thrown? clojure.lang.ExceptionInfo (go/entries {:go/links {"Li" "/"}})))
    (is (thrown? clojure.lang.ExceptionInfo (go/entries {:go/links {"x/../y" "/"}})))
    (is (thrown? clojure.lang.ExceptionInfo (go/entries {:go/links {"li" {:to "/" :ref "a&b=c"}}})))
    (is (thrown? clojure.lang.ExceptionInfo (go/entries {:go/links {"li" "https://elsewhere.example/"}}))
        "only site paths, so a /go/ link can't send people off-site")))

(deftest target
  (is (= "/pp/blog/a.html?campaign=aoc26&ref=li" (go/target-href ctx {:to "/blog/a.html" :ref "li"})))
  (is (= "/pp/?ref=x" (go/target-href {:data {:site {:site/base-path "/pp"}}} {:to "/" :ref "x"}))
      "no campaign set: ref only"))
