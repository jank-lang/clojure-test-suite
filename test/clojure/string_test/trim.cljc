(ns clojure.string-test.trim
  (:require clojure.string
            [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.string/trim

  ;; DOCSTRING:
  ;; clojure.string/trim
  ;; [s]
  ;; Removes whitespace from both ends of string.

  (deftest test-trim
    (testing "removes whitespace from both ends"
      (are [expected s] (= expected (clojure.string/trim s))
        "foo" "  foo  "
        "foo" "  foo"
        "foo" "foo  "
        "foo" "\tfoo\t"
        "foo" "\nfoo\n"
        "foo" "\r\nfoo \t\r\n"
        "foo bar" "  foo bar  "
        "foo \t bar" "  foo \t bar  "
        "foo" "foo"
        "" ""
        "" " \t\n\r "))))
