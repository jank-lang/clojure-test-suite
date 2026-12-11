(ns clojure.core-test.satisfies-qmark
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/satisfies?

  ;; DOCSTRING:
  ;; clojure.core/satisfies?
  ;; [protocol x]
  ;; Returns true if x satisfies the protocol

  ;; A protocol that some of the types below implement.
  (defprotocol Greet
    (greet [this] "Greets the thing."))

  ;; A second protocol, which some types implement and others do not.
  (defprotocol Describe
    (describe [this] "Describes the thing."))

  ;; A type that implements Greet in its own definition.
  (deftype Direct []
    Greet
    (greet [_] :direct))

  ;; A record that implements Greet in its own definition.
  (defrecord DirectRecord []
    Greet
    (greet [_] :direct-record))

  ;; A type that implements Greet only through extend-type.
  (deftype Extended [])

  (extend-type Extended
    Greet
    (greet [_] :extended))

  ;; A type that implements nothing.
  (deftype Plain [])

  ;; A type that is extended to Greet by a test, after it is defined.
  (deftype Latecomer [])

  ;; Extending a protocol to nil makes nil satisfy it.
  (extend-type nil
    Describe
    (describe [_] :nothing))

  (deftest test-satisfies?
    (testing "a type that implements the protocol in its own definition satisfies it"
      (is (satisfies? Greet (->Direct)))
      (is (satisfies? Greet (->DirectRecord))))

    (testing "a type that is extended to the protocol satisfies it"
      (is (satisfies? Greet (->Extended))))

    (testing "an extension made after the type is defined is reflected"
      (extend-type Latecomer Greet (greet [_] :latecomer))
      (is (satisfies? Greet (->Latecomer))))

    (testing "a value satisfies only the protocols that its type implements"
      (is (not (satisfies? Describe (->Direct))))
      (is (not (satisfies? Describe (->Extended))))
      (is (not (satisfies? Greet (->Plain))))
      (is (not (satisfies? Describe (->Plain)))))

    (testing "values whose types are not extended to the protocol do not satisfy it"
      (are [x] (not (satisfies? Greet x))
        nil
        1
        ""
        :greet
        []
        {}))

    (testing "nil satisfies a protocol only when the protocol is extended to nil"
      (is (satisfies? Describe nil))
      (is (not (satisfies? Greet nil))))))
