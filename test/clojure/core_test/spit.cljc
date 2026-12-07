(ns clojure.core-test.spit
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.core/spit

  ;; DOCSTRING:
  ;; clojure.core/spit
  ;; [f content & options]
  ;; Opposite of slurp.  Opens f with writer, writes content, then
  ;; closes f. Options passed to clojure.java.io/writer.

  (deftest test-spit
    (letfn [(spit-and-slurp [content]
              (p/with-temp-file [path]
                (spit path content)
                (slurp path)))]
      (testing "writes contents unchanged"
        (are [expected content] (= expected (spit-and-slurp content))
          "" ""
          " " " "
          "abc" "abc"
          "a\nb\nc" "a\nb\nc"
          "a\nb\nc\n" "a\nb\nc\n"
          "\n\n\n" "\n\n\n"
          "a\n\nb" "a\n\nb"
          "  padded  " "  padded  "
          "a\tb" "a\tb"
          "line 1\r\nline 2" "line 1\r\nline 2"
          "(a b c)" "(a b c)"
          "[1 2 3]" "[1 2 3]"
          "\"quoted\"" "\"quoted\""))

      (testing "writes large contents"
        (let [single-line (apply str (repeat 1000 "0123456789"))
              multi-line  (apply str (repeat 1000 "0123456789\n"))]
          (is (= single-line (spit-and-slurp single-line)))
          (is (= multi-line (spit-and-slurp multi-line)))))

      (testing "writes multi-byte characters"
        (is (= "héllo → 世界" (spit-and-slurp "héllo → 世界"))))

      (testing "replaces existing contents"
        (p/with-temp-file [path]
          (spit path "old contents")
          (spit path "new contents")
          (is (= "new contents" (slurp path)))))

      #?(:cljr nil
         :default
         (testing "appends when :append is true"
           (p/with-temp-file [path]
             (spit path "first")
             (spit path " second" :append true)
             (is (= "first second" (slurp path))))))

      (testing "supports the :encoding option"
        (p/with-temp-file [path]
          (spit path "héllo → 世界" :encoding "UTF-8")
          (is (= "héllo → 世界" (slurp path :encoding "UTF-8"))))))))
