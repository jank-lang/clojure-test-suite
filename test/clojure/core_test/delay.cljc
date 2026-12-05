(ns clojure.core-test.delay
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists] :as p]))

(when-var-exists clojure.core/delay

  ;; DOCSTRING:
  ;; clojure.core/delay
  ;; [& body]
  ;; Takes a body of expressions and yields a Delay object that will
  ;; invoke the body only the first time it is forced (with force or deref/@), and
  ;; will cache the result and return it on all subsequent force
  ;; calls. See also - realized?

  (deftest test-delay
    (testing "creating a delay does not evaluate its body"
      ;; If the body ran during construction, this exception would escape.
      (is (some? (delay (throw (ex-info "boom" {}))))))))
