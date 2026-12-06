(ns clojure.core-test.filterv
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/filterv

  ;; DOCSTRING:
  ;; clojure.core/filterv
  ;; [pred coll]
  ;; Returns a vector of the items in coll for which
  ;; (pred item) returns logical true. pred must be free of side-effects.

  (deftest test-filterv
    (testing "returns a vector of items for which the predicate is logically true"
      (are [expected pred coll] (= expected (filterv pred coll))
        [0 2 4] even? (range 6)
        [:a :b] keyword? [:a 1 :b 2]
        [[:a 1] [:c 3]] #(odd? (val %)) (sorted-map :a 1 :b 2 :c 3)
        [:b] #(= :b %) (sorted-set :a :b :c)
        [] even? nil
        [] even? []
        [] even? '()
        [] even? ""
        [] even? (range 0)
        [] (constantly false) [:a :b]
        [:a :b] (constantly true) [:a :b])

      (let [result (filterv even? '(1 2 3 4))]
        (is (= [2 4] result))
        (is (vector? result))))

    (testing "predicate result is interpreted as logical truth"
      (is (= [0 "yes"] (filterv identity [0 nil false "yes"])))
      (is (= [] (filterv (constantly nil) [:a :b])))
      (is (= [:a :b] (filterv (constantly 1) [:a :b]))))

    (testing "items pass through unchanged, including metadata"
      (let [a (with-meta [:a] {:k 1})
            b (with-meta [:b] {:k 2})
            result (filterv (constantly true) [a b])]
        (is (= [[:a] [:b]] result))
        (is (= {:k 1} (meta (first result))))
        (is (= {:k 2} (meta (second result))))))

    (testing "invalid predicates and collections"
      (are [pred] (p/thrown? (filterv pred [1 2 3]))
        nil
        1
        "a"
        true
        (char 97))

      (are [coll] (p/thrown? (filterv even? coll))
        1
        true
        false
        :a
        'a))))
