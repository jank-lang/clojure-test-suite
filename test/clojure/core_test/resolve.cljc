(ns clojure.core-test.resolve
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]])
  #?(:cljs
     (:require-macros [clojure.core-test.resolve
                       :refer [resolve-with-env]])))

(defmacro resolve-with-env [sym]
  (list 'quote (resolve &env sym)))

(when-var-exists clojure.core/resolve

  ;; DOCSTRING:
  ;; clojure.core/resolve
  ;; [sym]
  ;; [env sym]
  ;; same as (ns-resolve *ns* symbol) or (ns-resolve *ns* &env symbol)

  (deftest test-resolve
    (testing "resolves unqualified core symbols"
      (is (= #'inc (resolve 'inc))))

    (testing "resolves namespace-qualified symbols"
      (is (= #'test-resolve
             (resolve 'clojure.core-test.resolve/test-resolve))))
    (testing "resolves fully qualified class symbols"
      #?(:clj (is (= java.lang.Exception
                     (resolve 'java.lang.Exception)))
         :bb (is (= java.lang.Exception
                    (resolve 'java.lang.Exception)))
         :cljr (is (= System.Exception (resolve 'System.Exception)))
         :default nil))                 ; most impls won't do this

    (testing "returns nil for unresolvable symbols"
      (is (nil? (resolve 'resolve-test-missing-symbol))))

    ;; ClojureScript does not implement the `env` arity.
    #?@(:cljs
        []
        :default
        [(binding [*ns* (find-ns 'clojure.core-test.resolve)]
           (testing "resolves unqualified symbols in the current namespace"
             (is (= #'test-resolve (resolve 'test-resolve))))

           (testing "uses the compiler environment to exclude local symbols"
             (is (= #'inc (resolve-with-env inc)))
             (is (= #'test-resolve (resolve-with-env test-resolve)))
             (is (nil? (let [inc :local]
                         (resolve-with-env inc))))
             (is (nil? (let [test-resolve :local]
                         (resolve-with-env test-resolve))))
             (is (nil? (resolve-with-env resolve-test-missing-symbol)))))])))
