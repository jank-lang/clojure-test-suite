(ns clojure.core-test.prn
  (:require [clojure.test :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/prn

  ;; DOCSTRING:
  ;; clojure.core/prn
  ;; [& more]
  ;; Same as pr followed by (newline). Observes *flush-on-newline*

  (deftest test-prn
    (let [nl (with-out-str (prn))]
      (testing "the newline that prn writes"
        (is (contains? #{(str (char 10)) (str (char 13) (char 10))} nl)))
      (testing "strings are quoted and arguments are separated by a space"
        (is (= (str "\"a\" \"string\"" nl)
               (with-out-str (prn "a" "string")))))

      (testing "prn writes the same output as pr followed by a newline"
        (are [args] (= (str (with-out-str (apply pr args)) nl)
                       (with-out-str (apply prn args)))
          []
          ["a string"]
          ["a" "b"]
          [1 2 3]
          [nil :a 'b]
          [nil "a" 'b]
          [["a" "b"] {:a "b"}]))

      (testing "successive calls append their output in order"
        (is (= (str "\"a\"" nl "\"b\"" nl)
               (with-out-str (prn "a") (prn "b"))))))))
