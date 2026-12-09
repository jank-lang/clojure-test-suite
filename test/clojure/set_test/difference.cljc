(ns clojure.set-test.difference
  (:require [clojure.set :as set]
            [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.set/difference

  ;; DOCSTRING:
  ;; clojure.set/difference
  ;; [s1]
  ;; [s1 s2]
  ;; [s1 s2 & sets]
  ;; Return a set that is the first set without elements of the remaining sets

  (deftest test-difference
    (testing "one argument"
      (is (= #{} (set/difference #{})))
      (is (= #{nil 1} (set/difference #{nil 1}))))
    (testing "two arguments"
      (are [expected s1 s2]
          (= expected (set/difference s1 s2))
        #{} #{} #{}
        #{} #{} #{1}
        #{1 2 3} #{1 2 3} #{}
        #{1 3} #{1 2 3} #{2 4}
        #{1 3} #{1 3} #{2 4}
        #{} #{1 2} #{1 2 3 4}
        #{1} #{nil 1} #{nil}))
    (testing "hash-set and sorted-set inputs"
      (are [expected s1 s2]
          (= expected (set/difference s1 s2))
        #{1 3} (hash-set 1 2 3) (hash-set 2 4)
        #{1 3} (sorted-set 1 2 3) (sorted-set 2 4)
        #{1 3} (hash-set 1 2 3) (sorted-set 2 4)
        #{1 3} (sorted-set 1 2 3) (hash-set 2 4)))
    (testing "three or more arguments"
      (is (= #{1 4}
             (set/difference #{1 2 3 4} #{2} #{3})))
      (is (= #{1}
             (set/difference #{1 2 3 4 5} #{2 6} #{3 4} #{5 7})))
      (is (= #{1 2}
             (set/difference #{1 2} #{} #{3})))
      (is (= #{1 4}
             (set/difference (sorted-set 1 2 3 4)
                                     (hash-set 2)
                                     (sorted-set 3))))
      (is (= #{1}
             (set/difference (hash-set 1 2 3 4 5)
                                     (sorted-set 2 6)
                                     (hash-set 3 4)
                                     (sorted-set 5 7)))))
    (testing "metadata of retained elements is preserved"
      (let [retained (with-meta [:retained] {:tag :retained})
            removed (with-meta [:removed] {:tag :removed})
            result (set/difference #{retained removed} #{removed})]
        (is (= #{[:retained]} result))
        (is (= {:tag :retained} (meta (first result))))))
    (testing "metadata does not affect removal"
      (is (= #{}
             (set/difference #{(with-meta [:removed] {:tag :s1})}
                             #{[:removed]})))
      (is (= #{}
             (set/difference #{[:removed]}
                             #{(with-meta [:removed] {:tag :s2})}))))))
