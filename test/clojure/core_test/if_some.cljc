(ns clojure.core-test.if-some
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/if-some

  ;; DOCSTRING:
  ;; clojure.core/if-some
  ;; [bindings then]
  ;; [bindings then else & oldform]
  ;; bindings => binding-form test
  ;;
  ;; If test is not nil, evaluates then with binding-form bound to the
  ;; value of test, if not, yields else

  (deftest test-if-some
    (testing "a non-nil test runs `then` with the binding in scope"
      (is (= 1 (if-some [x 1] x :else)))
      (is (= false (if-some [x false] x :else)))
      (is (= 2 (if-some [x 1] (inc x) :else)))
      (is (= '(0 1 2) (if-some [s (range)] (take 3 s) :else)))
      ;; the binding is visible inside a function created in `then`
      (is (= false ((if-some [x false] (fn [] x) (fn [] :else))))))

    (testing "nil selects `else`, while false selects `then`"
      (is (= :else (if-some [x nil] :then :else)))
      (is (= :then (if-some [x false] :then :else)))
      (is (nil? (if-some [x nil] :then)))
      (is (false? (if-some [x false] x))))

    (testing "the binding is local to `then`"
      (is (= :inner (let [x :outer] (if-some [x :inner] x :else))))
      ;; `else` sees an outer binding rather than the binding from `if-some`
      (is (= :outer (let [x :outer] (if-some [x nil] :then x))))
      (is (= [false :inner-else]
             (if-some [x false]
               (if-some [y nil] [x y] [x :inner-else])
               :else))))

    (testing "the test expression is evaluated exactly once"
      (let [calls (atom 0)]
        (is (= false (if-some [x (do (swap! calls inc) false)] x :else)))
        (is (= 1 @calls)))
      (let [calls (atom 0)]
        (is (= :else (if-some [x (do (swap! calls inc) nil)] :then :else)))
        (is (= 1 @calls))))

    (testing "the binding form may destructure the test value"
      (is (= 1 (if-some [[x] [1 2]] x :else)))
      (is (= [1 '(2 3)] (if-some [[a & r] [1 2 3]] [a r] :else)))
      (is (= 1 (if-some [{:keys [a]} {:a 1}] a :else))))

    (testing "the non-nil test value, not the destructured bindings, selects a branch"
      ;; An empty vector is non-nil, even though its destructured value is nil.
      (is (nil? (if-some [[x] []] x :else)))
      (is (= :else (if-some [[x] nil] :then :else))))

    (testing "only the selected branch is evaluated"
      (is (= :then (if-some [x false] :then (throw (ex-info "unreachable" {})))))
      (is (= :else (if-some [x nil] (throw (ex-info "unreachable" {})) :else)))
      (let [log (atom [])]
        (is (= :then
               (if-some [x (do (swap! log conj :test) false)]
                 (do (swap! log conj [:then x]) :then)
                 (do (swap! log conj :else) :else))))
        (is (= [:test [:then false]] @log))))

    (testing "`then` and `else` are each a single form"
      (is (= :b (if-some [x false] (do :a :b) :else)))
      (is (= :b (if-some [x nil] :then (do :a :b)))))))
