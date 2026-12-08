(ns clojure.core-test.hash
  (:require [clojure.test :refer [are deftest testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/hash

  ;; DOCSTRING:
  ;; clojure.core/hash
  ;; [x]
  ;; Returns the hash code of its argument. Note this is the hash code
  ;; consistent with =, and thus is different than .hashCode for Integer,
  ;; Short, Byte and Clojure collections.

  (deftest test-hash
    (testing "equal values have equal hashes"
      (are [x y] (and (= x y)
                      (= (hash x) (hash y)))
        1 (int 1)
        [1 2] '(1 2)
        [1 2 3] (into [] '(1 2 3))
        {:a 1 :b 2} (array-map :b 2 :a 1)
        (array-map :a 1 :b 2) (hash-map :b 2 :a 1)
        (sorted-map :a 1 :b 2) (hash-map :b 2 :a 1)
        {:a 1 :b 2} (into {} [[:b 2] [:a 1]])
        #{1 2 3} (sorted-set 3 2 1)
        {:a [1 2]} {:a '(1 2)}
        (with-meta [1 2] {:source :left}) (with-meta [1 2] {:source :right})
        nil nil))))
