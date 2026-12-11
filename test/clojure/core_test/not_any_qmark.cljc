(ns clojure.core-test.not-any-qmark
  (:require [clojure.test :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/not-any?

  ;; DOCSTRING:
  ;; clojure.core/not-any?
  ;; [pred coll]
  ;; Returns false if (pred x) is logical true for any x in coll,
  ;; else true.

  (deftest test-not-any?
    (testing "No predicate result is truthy"
      (are [expected coll] (= expected (not-any? odd? coll))
        true nil
        true []
        true '()
        true [2 4 6]
        true #{2 4 6}))
    (testing "A truthy predicate result makes the result false"
      (are [expected pred coll] (= expected (not-any? pred coll))
        false even? [1 2 3]
        false odd? '(2 3 4)
        false (constantly :truthy) [nil]))
    (testing "False and nil predicate results are falsey"
      (is (true? (not-any? identity [nil false]))))
    (testing "Stops at a match in an infinite sequence"
      (is (false? (not-any? #(= 100 %) (range)))))))
