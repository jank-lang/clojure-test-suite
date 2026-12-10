(ns clojure.core-test.pmap
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/pmap

  ;; DOCSTRING:
  ;; clojure.core/pmap
  ;; ([f coll] [f coll & colls])
  ;; Like map, except f is applied in parallel. Semi-lazy in that the
  ;; parallel computation stays ahead of the consumption, but doesn't
  ;; realize the entire result unless required. Only useful for
  ;; computationally intensive functions where the time of f dominates
  ;; the coordination overhead.

  (def ^:dynamic *pmap-binding* :unbound)

  (deftest test-pmap
    (testing "one collection"
      (is (= [1 2 3 4 5] (pmap inc (range 5))))
      (is (empty? (pmap identity nil)))
      (is (= [0 1 2 3 4] (take 5 (pmap identity (range))))))

    (testing "multiple collections"
      (is (= [0 3 6 9] (pmap + (range 5) (range 5) (range 4))))
      (is (= [0 2 4] (pmap + (range 3) (range 5))))
      (is (empty? (pmap + (range 5) nil))))

    (testing "dynamic bindings are conveyed to worker functions"
      (binding [*pmap-binding* :bound]
        (is (= [:bound :bound :bound]
               (doall (pmap (fn [_] *pmap-binding*) [1 2 3])))))

      (is (= :unbound *pmap-binding*))

      (binding [*pmap-binding* :outer]
        (is (= [:outer :outer]
               (doall (pmap (fn [_] *pmap-binding*) [1 2]))))))
    
    (testing "dynamic bindings are conveyed through nested pmap calls"
      (binding [*pmap-binding* :outer]
        (is (= [[:outer [:outer :outer]]
                [:outer [:outer :outer]]]
               (doall (pmap (fn [_]
                              [*pmap-binding*
                               (doall (pmap (fn [_] *pmap-binding*) [1 2]))])
                            [1 2]))))
        (is (= [[:outer [:inner :inner]]
                [:outer [:inner :inner]]]
               (doall (pmap (fn [_]
                              [*pmap-binding*
                               (binding [*pmap-binding* :inner]
                                 (doall (pmap (fn [_] *pmap-binding*) [1 2])))])
                            [1 2]))))))

    (testing "exceptions from the mapping function"
      (is (p/thrown? (doall (pmap (fn [_] (throw (ex-info "boom" {}))) [1])))))))
