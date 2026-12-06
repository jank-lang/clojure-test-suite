(ns clojure.core-test.bytes
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/bytes

  ;; DOCSTRING:
  ;; clojure.core/bytes
  ;; [xs]
  ;; Casts to bytes[]

  (deftest test-bytes
    #?(:cljs
       (testing "returns its argument unchanged in ClojureScript"
         (let [value [1 2 3]]
           (is (identical? value (bytes value)))))
       :default
       (testing "casts an existing byte array"
         (let [array (bytes (byte-array [1 2 3]))]
           (is (= 3 (alength array)))
           (are [expected index] (= expected (aget array index))
             1 0
             2 1
             3 2))))

    (testing "nil remains nil"
      (is (nil? (bytes nil))))

    #?(:cljs nil
       :default
       (testing "does not convert a sequence into a byte array"
         (is (p/thrown? (bytes [1 2 3])))))))
