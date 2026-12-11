(ns clojure.core-test.vswap-bang
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/vswap!

  ;; DOCSTRING:
  ;; clojure.core/vswap!
  ;; [vol f & args]
  ;; Non-atomically swaps the value of the volatile as if:
  ;; (apply f current-value-of-vol args). Returns the value that
  ;; was swapped in.

  (deftest test-vswap!
    (testing "updates the volatile and returns the new value"
      (let [v (volatile! 1)
            result (vswap! v inc)]
        (is (= 2 result))
        (is (= 2 @v))))

    (testing "applies additional arguments to the function"
      (let [v (volatile! 10)
            result (vswap! v + 2 3)]
        (is (= 15 result))
        (is (= 15 @v))))

    (testing "uses the current value on each swap"
      (let [v (volatile! 1)]
        (is (= 3 (vswap! v + 2)))
        (is (= 6 (vswap! v * 2)))
        (is (= 6 @v))))

    (testing "invokes the function once"
      (let [v (volatile! 1)
            calls (volatile! 0)]
        (vswap! v (fn [current]
                    (vswap! calls inc)
                    (inc current)))
        (is (= 1 @calls))))

    (testing "leaves the volatile unchanged when the function throws"
      (let [v (volatile! 1)]
        (is (p/thrown? (vswap! v (fn [_] (throw (ex-info "boom" {}))))))
        (is (= 1 @v))))))
