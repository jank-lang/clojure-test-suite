(ns clojure.core-test.force
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/force

  ;; DOCSTRING:
  ;; clojure.core/force
  ;; [x]
  ;; If x is a Delay, returns the (possibly cached) value of its expression, else returns x

  (deftest test-force
    (testing "non-delay values are returned unchanged"
      (are [expected x] (= expected (force x))
        nil nil
        false false
        true true
        0 0
        :value :value
        [1 2] [1 2]
        {:a 1} {:a 1})
      (let [x [1 2]]
        (is (identical? x (force x)))))

    (testing "a delay's value is returned and reused"
      (let [calls (atom 0)
            delayed (delay (swap! calls inc))]
        (is (= 0 @calls))
        (is (= 1 (force delayed)))
        (is (= 1 (force delayed)))
        (is (= 1 @calls))))

    (testing "falsey delay values are returned"
      (is (nil? (force (delay nil))))
      (is (false? (force (delay false)))))

    (testing "exceptions thrown when forcing a delay are propagated"
      (is (p/thrown? (force (delay (throw (ex-info "boom" {})))))))))
