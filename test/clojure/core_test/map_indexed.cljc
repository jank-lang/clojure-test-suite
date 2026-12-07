(ns clojure.core-test.map-indexed
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/map-indexed

  ;; DOCSTRING:
  ;; clojure.core/map-indexed
  ;; [f]
  ;; [f coll]
  ;; Returns a lazy sequence consisting of the result of applying f to 0
  ;; and the first item of coll, followed by applying f to 1 and the second
  ;; item in coll, etc, until coll is exhausted. Thus function f should
  ;; accept 2 arguments, index and item. Returns a stateful transducer when
  ;; no collection is provided.

  (deftest test-map-indexed
    (testing "arity 1 (transducer)"
      (let [xf (map-indexed (fn [index item] [index item]))]
        (is (fn? xf))
        (is (= [[0 :a] [1 :b] [2 :c]]
               (into [] xf [:a :b :c])))
        ;; Each transduction starts indexing at zero.
        (is (= [[0 :x] [1 :y]]
               (into [] xf [:x :y])))
        ;; A downstream take can stop processing an infinite input.
        (is (= [[0 0] [1 1] [2 2]]
               (into [] (comp xf (take 3)) (range)))))
      (is (= [[0 10] [1 20] [2 30]]
             (transduce (map-indexed vector) conj [10 20 30]))))

    (testing "arity 2 (lazy sequence)"
      (let [result (map-indexed vector [:a :b :c])]
        (is (p/lazy-seq? result))
        (is (not (realized? result)))
        (is (= [[0 :a] [1 :b] [2 :c]] result)))

      (are [expected coll] (= expected (map-indexed vector coll))
        [[0 :a] [1 :b]] '(:a :b)
        [] nil
        [] [])

      (testing "infinite input"
        (let [result (map-indexed vector (range))]
          (is (p/lazy-seq? result))
          (is (not (realized? result)))
          (is (= [[0 0] [1 1] [2 2] [3 3] [4 4]] (take 5 result))))))))
