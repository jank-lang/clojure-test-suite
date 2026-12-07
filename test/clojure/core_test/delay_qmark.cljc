(ns clojure.core-test.delay-qmark
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/delay?

  ;; DOCSTRING:
  ;; clojure.core/delay?
  ;; [x]
  ;; returns true if x is a Delay created with delay

  (deftest test-delay?
    (testing "returns true before and after force"
      (let [d (delay :value)]
        (is (delay? d))
        (force d)
        (is (delay? d))))

    (testing "returns false for values that are not delays"
      (are [x] (not (delay? x))
        nil
        false
        1
        "value"
        []
        {}))

    (when-var-exists promise
      (is (not (delay? (promise)))))

    (when-var-exists future
      (is (not (delay? (future :value)))))))
