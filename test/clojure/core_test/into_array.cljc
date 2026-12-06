(ns clojure.core-test.into-array
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/into-array

  ;; DOCSTRING:
  ;; clojure.core/into-array
  ;; [aseq]
  ;; [type aseq]
  ;; Returns an array with components set to the values in aseq. The array's
  ;; component type is type if provided, or the type of the first value in
  ;; aseq if present, or Object. All values in aseq must be compatible with
  ;; the component type. Class objects for the primitive types can be obtained
  ;; using, e.g., Integer/TYPE.

  (deftest test-into-array
    (testing "one-argument arity copies sequence values in order"
      (are [expected aseq] (= expected (vec (into-array aseq)))
        [] []
        [] nil
        ["a" "b" "c"] ["a" "b" "c"]
        ["a" "b" "c"] (list "a" "b" "c")
        ["a" "b" "c"] (map identity ["a" "b" "c"])
        [false false] [false false]
        [1 2 3] [1 2 3])
      (testing "one-argument arity infers component type from first value"
        #?(:cljs nil
           :bb nil
           :default
           (is (p/thrown? (into-array ["a" 1])))))
      (testing "elements are retained as-is"
        (let [value (with-meta {:answer 42} {:source :test})
              result (into-array [value])]
          (is (identical? value (aget result 0)))
          (is (= {:source :test} (meta (aget result 0)))))))

    (testing "two-argument arity uses the supplied component type"
      (let [string-type #?(:cljr System.String
                           :cljs js/Object
                           :default String)
            object-type #?(:cljs js/Object
                           :default Object)]
        (is (= ["a" "b"] (vec (into-array string-type ["a" "b"]))))
        (is (= [1 "a"] (vec (into-array object-type [1 "a"]))))
        #?(:cljs nil
           :default
           (is (p/thrown? (into-array string-type ["a" 1]))))
        #?(:cljs nil
           :cljr nil
           :default
           (is (= [1 2 3] (vec (into-array Integer/TYPE [1 2 3])))))))))
