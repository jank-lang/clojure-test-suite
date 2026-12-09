(ns clojure.core-test.locking
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/locking

  ;; DOCSTRING:
  ;; clojure.core/locking
  ;; [x & body]
  ;; Executes exprs in an implicit do, while holding the monitor of x.
  ;; Will release the monitor of x in all circumstances.

  (deftest test-locking
    (testing "body forms run in order and the last value is returned"
      (let [lock (atom nil)
            seen (atom [])]
        (is (= :last
               (locking lock
                 (swap! seen conj :first)
                 (swap! seen conj :second)
                 :last)))
        (is (= [:first :second] @seen))
        (is (nil? (locking lock)))))

    #?@(:cljs []
        :default
        [(testing "another thread waits until the monitor is released"
           (let [lock (atom nil)
                 start (promise)
                 attempting (promise)
                 acquired (promise)]
             (future
               @start
               (deliver attempting :attempting)
               (deliver acquired (locking lock :acquired)))
             (locking lock
               (deliver start :start)
               (is (= :attempting (deref attempting 5000 ::timeout)))
               (is (= ::timeout (deref acquired 100 ::timeout))
                   "another thread waits while the monitor is held"))
             (is (= :acquired (deref acquired 5000 ::timeout))
                 "another thread enters when the monitor is released")))])

    (testing "exceptions propagate and the monitor is released"
      (let [lock (atom nil)]
        (is (p/thrown? (locking lock
                         (throw (ex-info "boom" {})))))
        #?@(:cljs []
            :default
            [(let [acquired (promise)]
               (future
                 (deliver acquired (locking lock :acquired)))
               (is (= :acquired (deref acquired 5000 ::timeout))
                   "another thread can acquire the monitor after the exception"))])))))
