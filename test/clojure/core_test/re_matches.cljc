(ns clojure.core-test.re-matches
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/re-matches

  ;; DOCSTRING:
  ;; clojure.core/re-matches
  ;; [re s]
  ;; Returns the match, if any, of string to pattern, using
  ;; java.util.regex.Matcher.matches().  Uses re-groups to return the
  ;; groups.

  (deftest test-re-matches
    (testing "return value shape"
      ;; Without capturing groups, the whole match is returned as a
      ;; plain string.
      (let [result (re-matches #"b+" "bbb")]
        (is (string? result))
        (is (= "bbb" result)))

      ;; With capturing groups, a vector of the whole match followed by
      ;; the groups is returned.
      (let [result (re-matches #"a(b+)c" "abbbc")]
        (is (vector? result))
        (is (= ["abbbc" "bbb"] result)))

      ;; No match returns `nil`.
      (is (nil? (re-matches #"z+" "abc")))
      (is (nil? (re-matches #"b+" ""))))

    (testing "the pattern must match the entire string"
      ;; Unlike `re-find`, a match in the middle of the string is not
      ;; enough: the pattern has to consume the whole string, so a
      ;; partial match returns `nil`.
      (is (nil? (re-matches #"b+" "abbbc")))
      (is (nil? (re-matches #"abc" "abcd")))
      (is (nil? (re-matches #"bcd" "abcd"))))

    (testing "capturing groups"
      (is (= ["abbbc" "bbb" "c"] (re-matches #"a(b+)(c)" "abbbc")))
      (is (= ["10-20" "10" "20"] (re-matches #"(10)-(20)" "10-20"))))

    (testing "exception cases"
      (is (p/thrown? (re-matches #"a" nil)))
      (is (p/thrown? (re-matches #"a" 42))))))
