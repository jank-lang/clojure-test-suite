(ns clojure.core-test.isa-qmark
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/isa?

  ;; DOCSTRING:
  ;; clojure.core/isa?
  ;; [child parent]
  ;; [h child parent]
  ;; Returns true if (= child parent), or child is directly or indirectly derived from
  ;; parent, either via a Java type inheritance relationship or a
  ;; relationship established via derive. h must be a hierarchy obtained
  ;; from make-hierarchy, if not supplied defaults to the global
  ;; hierarchy

  (deftest test-isa?
    (testing "equality"
      (are [expected child parent] (= expected (isa? child parent))
                                   true ::same ::same
                                   true [::same] [::same]
                                   true nil nil
                                   false ::child ::parent))

    (testing "explicit hierarchy"
      (let [h (-> (make-hierarchy)
                  (derive ::child ::parent)
                  (derive ::grandchild ::child))]
        (are [expected child parent] (= expected (isa? h child parent))
                                     true ::child ::child
                                     true ::child ::parent
                                     true ::grandchild ::parent
                                     false ::parent ::child
                                     false ::unrelated ::parent)))

    (testing "global hierarchy"
      (try
        (derive ::global-child ::global-parent)
        (is (isa? ::global-child ::global-parent))
        (is (not (isa? ::global-parent ::global-child)))
        (finally
          (underive ::global-child ::global-parent))))))
