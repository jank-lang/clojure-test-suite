(ns clojure.core-test.promise
  (:require [clojure.test :as t :refer [deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/promise

  ;; DOCSTRING:
  ;; clojure.core/promise
  ;; []
  ;; Returns a promise object that can be read with deref/@, and set,
  ;; once only, with deliver. Calls to deref/@ prior to delivery will
  ;; block, unless the variant of deref with timeout is used. All
  ;; subsequent derefs will return the same delivered value without
  ;; blocking. See also - realized?.

  ;; Everything that needs a value to be delivered (what a read after delivery
  ;; returns, that delivery happens once only, that a delivery releases blocked
  ;; reads) is `deliver`'s contract and is tested with `deliver`. These tests
  ;; stick to a promise that has had nothing delivered to it.
  (deftest test-promise
    (testing "promise creates a new promise object"
      (is (some? (promise)) "a promise is an object, not nil")
      (is (not (identical? (promise) (promise)))
          "each call returns a promise of its own"))

    (testing "a new promise holds no value"
      (is (false? (realized? (promise))) "a fresh promise is not realized"))

    (testing "an undelivered promise is read with the timeout variant of deref"
      ;; The one-argument deref blocks until a value is delivered, so the
      ;; timeout variant is the only way to read an undelivered promise.
      (let [prms (promise)]
        (is (= ::timed-out (deref prms 20 ::timed-out))
            "returns timeout-val rather than blocking")
        (is (false? (realized? prms))
            "a timed-out read does not realize the promise"))
      (is (nil? (deref (promise) 20 nil)) "timeout-val may be nil"))))
