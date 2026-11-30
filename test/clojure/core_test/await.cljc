(ns clojure.core-test.await
  (:require [clojure.test :as t :refer [deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists sleep] :as p]))

(when-var-exists clojure.core/await

  ;; DOCSTRING:
  ;; clojure.core/await
  ;; [& agents]
  ;; Blocks the current thread (indefinitely!) until all actions
  ;; dispatched thus far, from this thread or agent, to the agent(s) have
  ;; occurred.  Will block on failed agents.  Will never return if
  ;; a failed agent is restarted with :clear-actions true or shutdown-agents was called.

  (deftest test-await

    ;; The docstring says nothing about a return value, so the contract is
    ;; only that the call returns; the `future` keeps a regression from
    ;; hanging the test run.
    (testing "returns when there is nothing to wait for"
      (is (= ::returned (deref (future (await) ::returned) 10000 ::timed-out))
          "no agents")
      (is (= ::returned (deref (future (await (agent 0)) ::returned) 10000 ::timed-out))
          "an agent with no actions dispatched"))

    (testing "waits for the actions dispatched so far"
      (let [agnt (agent 0)]
        (dotimes [_ 5] (send agnt inc))
        (await agnt)
        (is (= 5 @agnt) "every action dispatched before the call has occurred")))

    (testing "waits for every agent it is given"
      (let [a1 (agent 0)
            a2 (agent 0)
            a3 (agent 0)]
        (send a1 inc)
        (send a2 inc)
        (send a3 inc)
        (await a1 a2 a3)
        (is (= 1 @a1))
        (is (= 1 @a2))
        (is (= 1 @a3))))

    (testing "blocks the calling thread until the actions occur"
      (let [agnt (agent 0)
            started (promise)
            release (promise)]
        (send-off agnt (fn [state] (deliver started :started) @release (inc state)))
        (is (= :started (deref started 10000 ::timed-out)) "the action is running")
        (let [awaiter (future (await agnt) @agnt)]
          (is (= ::still-blocked (deref awaiter 500 ::still-blocked))
              "await does not return while the action is still running")
          (deliver release :released)
          (is (= 1 (deref awaiter 10000 ::timed-out))
              "await returns once the action has occurred"))))

    (testing "failed agents"
      (let [agnt (agent 0)]
        (send agnt (fn [_] (throw (ex-info "failing action" {}))))
        ;; The failure is recorded asynchronously, so wait for it rather
        ;; than racing the action. (`await-for` cannot be used here: on
        ;; ClojureCLR it throws if it dispatches to the agent before the
        ;; failure has been recorded.)
        (loop [n 0]
          (when (and (nil? (agent-error agnt)) (< n 5000))
            (sleep 1)
            (recur (inc n))))
        (is (some? (agent-error agnt)))
        ;; The docstring says that `await` "will block on failed agents", so
        ;; it does not return as if the actions had occurred: it throws
        ;; because the agent is failed. The other "never returns" cases (a
        ;; restart with :clear-actions true, or shutdown-agents) cannot be
        ;; tested without hanging the test run.
        (is (p/thrown? (await agnt)))))))
