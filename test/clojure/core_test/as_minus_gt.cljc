(ns clojure.core-test.as-minus-gt
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/as->

  ;; DOCSTRING:
  ;; clojure.core/as->
  ;; [expr name & forms]
  ;; Binds name to expr, evaluates the first form in the lexical context
  ;; of that binding, then binds name to that result, repeating for each
  ;; successive form, returning the result of the last form.

  (deftest test-as->
    (testing "with no forms, expr is returned unchanged"
      (are [expected expr] (= expected (as-> expr value))
        42 42
        nil nil
        false false
        [1 2] [1 2]
        {:a 1} {:a 1}
        "abc" "abc")
      (let [evaluations (atom 0)]
        (is (= :expr
               (as-> (do (swap! evaluations inc) :expr) value)))
        (is (= 1 @evaluations))))

    (testing "the name can appear in different argument positions"
      (is (= 83
             (as-> 2 value
               (* value 10)
               (- 100 value)
               (+ 1 value 2)))))

    (testing "name is a lexical binding in each form"
      (let [x :outer]
        (is (= [:inner :inner] (as-> :inner x [x x])))
        (is (= :outer x)))
      (let [offset 4]
        (is (= 7 (as-> 3 value (+ value offset))))))

    (testing "expr and forms are evaluated once, in order"
      (let [events (atom [])]
        (is (= 6 (as-> (do (swap! events conj :expr) 1) value
                   (do (swap! events conj :first) (+ value 2))
                   (do (swap! events conj :second) (* value 2)))))
        (is (= [:expr :first :second] @events))))

    (testing "nil and false results continue through the forms"
      (is (= :continued-from-nil
             (as-> :start value
               (if (= value :start) nil value)
               (if (nil? value) :continued-from-nil :unexpected))))
      (is (= :continued-from-false
             (as-> :start value
               (if (= value :start) false value)
               (if (false? value) :continued-from-false :unexpected)))))

    (testing "as-> composes with itself"
      (is (= 10 (as-> (as-> 2 inner (+ inner 3)) outer
                  (* outer 2)))))))
