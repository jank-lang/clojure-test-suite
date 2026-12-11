
(ns clojure.core-test.when-some
  (:require [clojure.test :as t :refer [deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists when-some

  ;; DOCSTRING:
  ;; clojure.core/when-some
  ;; ([bindings & body])
  ;; Macro
  ;; bindings => binding-form test

  ;; When test is not nil, evaluates body with binding-form bound to the
  ;; value of test

  (deftest test-when-some
    (testing "basic single-binding tests using vectors or nil"
      (is (= [0 1 2 3 4] (when-some [x [0 1 2 3 4]] x)))
      (is (= [nil] (when-some [x [nil]] x)))
      (is (= [1 2] (when-some [[x y] [1 2]] [x y])))
      (is (= [] (when-some [x []] x))))
    (testing "side effects don't get evaluated"
      (let [test-atom (atom nil)]
        (is (nil? (when-some [x nil] (reset! test-atom 1) x)))
        (is (nil? @test-atom))))
    (testing "test expression is evaluated once"
      (let [evaluations (atom 0)]
        (is (= 1 (when-some [x (do (swap! evaluations inc) @evaluations)] x)))
        (is (= 1 @evaluations))))
    (testing "basic single-binding tests using seqs"
      (is (= '(0 1 2 3 4) (when-some [x (range 5)] x))))
    (testing "infinite seqs can be used as the test value"
      (is (= 0 (when-some [x (range)] (first x)))))
    (testing "body evaluates multiple forms"
      (let [calls (atom 0)]
        (is (= :result (when-some [x 1]
                         (swap! calls + x)
                         (swap! calls + x)
                         :result)))
        (is (= 2 @calls))))
    (testing "unlike when-let, we're looking for not-nil specifically, so false evaluates"
      (is (= false (when-some [x false] x))))
    (testing "without a body, truth doesn't matter"
      (is (nil? (when-some [x nil])))
      (is (nil? (when-some [x false])))
      (is (nil? (when-some [x true]))))))
