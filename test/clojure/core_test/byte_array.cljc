(ns clojure.core-test.byte-array
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/byte-array

  ;; DOCSTRING:
  ;; clojure.core/byte-array
  ;; [size-or-seq]
  ;; [size init-val-or-seq]
  ;; Creates an array of bytes

  (deftest test-byte-array
    (testing "one-argument arity"
      (testing "a size creates a zero-initialized byte array"
        (is (= [0 0 0] (vec (byte-array 3))))
        (is (= [] (vec (byte-array 0)))))
      (testing "a sequence creates a byte array with the same values in order"
        (is (= [0 1 2 127]
               (vec (byte-array [0 1 2 127]))))
        (is (= [1 2 3]
               (vec (byte-array '(1 2 3))))))
      (testing "sequence values outside the signed-byte range are narrowed to bytes"
        (is (= #?(:cljr [128 255 127]
                  :default [-128 -1 127])
               (vec (byte-array [128 -1 -129])))))
      (testing "nil is an empty sequence"
        (is (= [] (vec (byte-array nil))))))

    (testing "two-argument arity"
      (testing "a byte scalar initializes every element"
        (is (= [4 4 4] (vec (byte-array 3 (byte 4))))))
      (testing "nil size throws and nil initializer leaves zeroes"
        (is (p/thrown? (byte-array nil [1 2])))
        (is (= [0 0 0] (vec (byte-array 3 nil)))))
      (testing "a sequence initializes the array"
        (is (= [4 5 6]
               (vec (byte-array 3 [4 5 6]))))
        (is (= #?(:cljr [128 255 127] :default [-128 -1 127])
               (vec (byte-array 3 [128 -1 -129])))))
      (testing "a sequence is padded or truncated to the requested size"
        (is (= [1 2 0 0]
               (vec (byte-array 4 [1 2]))))
        (is (= [1 2]
               (vec (byte-array 2 [1 2 3 4])))))
      (testing "a sequence initializes elements in order"
        (is (= [4 5 6]
               (vec (byte-array 3 '(4 5 6)))))))))
