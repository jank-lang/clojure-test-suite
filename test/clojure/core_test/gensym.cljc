(ns clojure.core-test.gensym
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/gensym

  ;; DOCSTRING:
  ;; clojure.core/gensym
  ;; []
  ;; [prefix-string]
  ;; Returns a new symbol with a unique name. If a prefix string is
  ;; supplied, the name is prefix# where # is some unique number. If
  ;; prefix is not supplied, the prefix is 'G__'.

  (deftest test-gensym
    (testing "no-argument arity"
      (let [symbols (repeatedly 3 gensym)
            names (map name symbols)]
        (is (every? symbol? symbols))
        (is (every? #(re-matches #"G__\d+" %) names))
        (is (= (count names) (count (distinct names))))))

    (testing "prefix-string arity"
      (let [prefix "gensym-test-"
            symbols (repeatedly 3 #(gensym prefix))
            names (map name symbols)
            suffixes (map #(subs % (count prefix)) names)]
        (is (every? symbol? symbols))
        (is (every? #(= prefix (subs % 0 (count prefix))) names))
        (is (every? #(re-matches #"\d+" %) suffixes))
        (is (= (count names) (count (distinct names))))))))
