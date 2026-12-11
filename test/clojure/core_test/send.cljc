(ns clojure.core-test.send
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists send

  ;; DOCSTRING:
  ;; clojure.core/send
  ;; [a f & args]
  ;; Dispatch an action to an agent. Returns the agent immediately.
  ;; Subsequently, in a thread from a thread pool, the state of the agent
  ;; will be set to the value of:
  ;;
  ;; (apply action-fn state-of-agent args)

  (deftest test-send
    (testing "returns the agent without waiting for the action to complete"
      (let [agnt (agent 0)
            release (promise)
            done (promise)]
        (is (identical? agnt (send agnt (fn [state]
                                          ;; bounded wait: if send blocked on the action,
                                          ;; this fails the test instead of hanging the run
                                          (deref release 10000 nil)
                                          (deliver done :done)
                                          (inc state)))))
        (is (not (realized? done)) "send returned while the action was still blocked")
        (deliver release :released)
        (is (= :done (deref done 10000 ::timed-out)))
        (await agnt)
        (is (= 1 @agnt))))

    (testing "applies the action to the agent state and supplied arguments"
      (let [agnt (agent 10)]
        (is (identical? agnt (send agnt + 2 3)))
        (await agnt)
        (is (= 15 @agnt))))

    (testing "conveys dynamic bindings to the action"
      (let [agnt (agent nil)]
        (is (not= 17 *print-length*) "*print-length* is not 17 before the binding form")
        (binding [*print-length* 17]
          (send agnt (fn [_] *print-length*)))
        (await agnt)
        (is (= 17 @agnt))))

    (testing "conveys dynamic bindings through a nested send"
      (let [outer (agent nil)
            inner (agent nil)]
        (is (not= 17 *print-length*) "*print-length* is not 17 before the binding form")
        (binding [*print-length* 17]
          (send outer (fn [_]
                        (binding [*print-length* (+ *print-length* 10)]
                          (send inner (fn [_] *print-length*)))
                        *print-length*)))
        ;; await outer first: the nested send is dispatched when the outer
        ;; action completes, so await inner can only wait for it after that
        (await outer)
        (await inner)
        (is (= 17 @outer) "the outer action saw the caller's binding")
        (is (= 27 @inner) "the inner action saw the rebinding made inside the outer action")))))
