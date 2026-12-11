(ns clojure.core-test.test
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/test

  ;; DOCSTRING:
  ;; clojure.core/test
  ;; [v]
  ;; test [v] finds fn at key :test in var metadata and calls it,
  ;; presuming failure will throw exception

  ;; The test runner also calls every :test fn in this namespace, so the
  ;; counters are reset before each call to `test`, and `failing-var` only
  ;; throws while `fail?` is set.
  (def calls (atom 0))
  (def test-calls (atom 0))
  (def other-calls (atom 0))
  (def fail? (atom false))

  (defn calls-var
    {:test #(swap! calls inc)}
    [])

  (defn other-key-var
    {:test #(swap! test-calls inc)
     :other #(swap! other-calls inc)}
    [])

  (defn failing-var
    {:test #(when @fail? (throw (ex-info "failure" {})))}
    [])

  (defn no-test-var
    []
    (swap! test-calls inc))

  (deftest test-test
    (testing "calls the fn stored at :test in the var's metadata"
      (reset! calls 0)
      (test #'calls-var)
      (is (= 1 @calls)))

    (testing "only the fn at the :test key is called"
      (reset! test-calls 0)
      (reset! other-calls 0)
      (test #'other-key-var)
      (is (= 1 @test-calls))
      (is (= 0 @other-calls)))

    (testing "does nothing when the var has no :test metadata"
      (reset! test-calls 0)
      (test #'no-test-var)
      (is (= 0 @test-calls)))

    (testing "exception cases"
      (reset! fail? true)
      (is (p/thrown? (test #'failing-var)))
      (reset! fail? false))))
