(ns clojure.core-test.future
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/future

  ;; DOCSTRING:
  ;; clojure.core/future
  ;; [& body]
  ;; Takes a body of expressions and yields a future object that will
  ;; invoke the body in another thread, and will cache the result and
  ;; return it on all subsequent calls to deref/@. If the computation has
  ;; not yet finished, calls to deref/@ will block, unless the variant of
  ;; deref with timeout is used. See also - realized?.

  (deftest test-future
    (testing "runs its body asynchronously"
      (let [started (promise)
            release (promise)
            f (future
                (deliver started :started)
                (deref release 5000 ::timeout)
                :done)]
        (try
          (is (= :started (deref started 5000 ::timeout))
              "The body runs while the caller is still active")
          (is (not (realized? f))
              "The future is returned while its computation is still pending")
          (finally
            (deliver release :continue)))
        (is (= :done (deref f 5000 ::timeout)))))

    (testing "evaluates body forms in order and returns the last value"
      (let [events (atom [])
            f (future
                (swap! events conj :first)
                (swap! events conj :second)
                :done)]
        (is (= :done @f))
        (is (= [:first :second] @events))))
    (testing "an empty body returns nil"
      (is (nil? @(future))))

    (testing "caches its result and does not re-run the body"
      (let [calls (atom 0)
            f (future (swap! calls inc))]
        (is (= 1 @f))
        (is (= 1 @f))
        (is (= 1 @calls))))

    (testing "caches nil and false results"
      (testing "caches nil"
        (let [calls (atom 0)
              f (future
                  (swap! calls inc)
                  nil)]
          (is (nil? @f))
          (is (nil? @f))
          (is (= 1 @calls))))
      (testing "caches false"
        (let [calls (atom 0)
              f (future
                  (swap! calls inc)
                  false)]
          (is (= false @f))
          (is (= false @f))
          (is (= 1 @calls)))))))
