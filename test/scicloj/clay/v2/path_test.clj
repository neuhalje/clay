(ns scicloj.clay.v2.path-test
  (:require [clojure.test :refer [deftest testing is]]
            [clojure.string :as str]
            [babashka.fs :as fs]
            [scicloj.clay.v2.api :as clay]
            [scicloj.clay.v2.util.path :as path]))

(def file-path
  "src/scicloj/clay/v2/config.clj")

(deftest file-git-url-test
  (testing "Different forges via :url-template"
    (testing "defaults to the GitHub style blob URL"
      (is (= (str "https://github.com/scicloj/clay/blob/main/" file-path)
             (path/file-git-url {:git-url "https://github.com/scicloj/clay"
                                 :branch  "main"}
                                file-path))))
    (testing "a nil :url-template falls back to the default"
      (is (= (str "https://github.com/scicloj/clay/blob/main/" file-path)
             (path/file-git-url {:git-url      "https://github.com/scicloj/clay"
                                 :branch       "main"
                                 :url-template nil}
                                file-path))))
    (testing "Forgejo/Gitea style URL via :url-template"
      (is (= (str "https://my.forgejo.example/my-user/my-repo/src/branch/main/"
                  file-path)
             (path/file-git-url {:git-url      "https://my.forgejo.example/my-user/my-repo"
                                 :branch       "main"
                                 :url-template "{git-url}/src/branch/{branch}/{path}"}
                                file-path))))
    (testing "GitLab style URL via :url-template"
      (is (= "https://gitlab.com/foo/bar/-/blob/dev/src/a.clj"
             (path/file-git-url {:git-url      "https://gitlab.com/foo/bar"
                                 :branch       "dev"
                                 :url-template "{git-url}/-/blob/{branch}/{path}"}
                                "src/a.clj"))))
    (testing "replacement values containing regex replacement characters are kept literally"
      (is (= "https://example.org/r/blob/feature$1\\x/a.clj"
             (path/file-git-url {:git-url "https://example.org/r"
                                 :branch  "feature$1\\x"}
                                "a.clj"))))))
