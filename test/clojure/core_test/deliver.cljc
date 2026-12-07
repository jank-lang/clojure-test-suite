(ns clojure.core-test.deliver
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/deliver

  ;; DOCSTRING:
  ;; clojure.core/deliver
  ;; [promise val]
  ;; Delivers the supplied value to the promise, releasing any pending
  ;; derefs. A subsequent call to deliver on a promise will have no effect.

  (deftest test-deliver
    (testing "delivers the supplied value to a promise"
      (are [expected value]
          (let [p (promise)]
            ;; Note that eval order is important here
            (= [expected expected]
               [@(deliver p value) @p]))
        :delivered :delivered
        nil nil
        false false))

    (testing "a subsequent delivery has no effect"
      (let [p (promise)]
        (deliver p :first)
        (deliver p :second)
        (is (= :first @p))))

    (testing "releases pending derefs"
      (let [p (promise)
            readiness-signals [(promise) (promise)]
            waiters (mapv (fn [signal]
                            (future
                              (deliver signal :ready)
                              @p))
                          readiness-signals)]
        (is (= [:ready :ready]
               (mapv #(deref % 10000 :timed-out) readiness-signals)))
        (is (every? (complement realized?) waiters))
        (deliver p :released)
        (is (= [:released :released]
               (mapv #(deref % 10000 :timed-out) waiters)))))))
