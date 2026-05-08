package com.study.backend.service;

import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Provides the best reading resource URL for a given topic.
 * Uses a keyword-based routing strategy to direct users to the most
 * relevant documentation, tutorial site, or reference.
 *
 * Future: replace with a search API (e.g., Google Custom Search) for
 * fully dynamic discovery.
 */
@Service
public class ArticleService {

    // Topic keyword → best resource URL
    private static final Map<String, String> RESOURCE_MAP = Map.ofEntries(
        // CS Fundamentals
        Map.entry("dynamic programming", "https://www.geeksforgeeks.org/dynamic-programming/"),
        Map.entry("graph", "https://www.geeksforgeeks.org/graph-data-structure-and-algorithms/"),
        Map.entry("tree", "https://www.geeksforgeeks.org/binary-tree-data-structure/"),
        Map.entry("sorting", "https://www.geeksforgeeks.org/sorting-algorithms/"),
        Map.entry("searching", "https://www.geeksforgeeks.org/searching-algorithms/"),
        Map.entry("linked list", "https://www.geeksforgeeks.org/data-structures/linked-list/"),
        Map.entry("stack", "https://www.geeksforgeeks.org/stack-data-structure/"),
        Map.entry("queue", "https://www.geeksforgeeks.org/queue-data-structure/"),
        Map.entry("hash", "https://www.geeksforgeeks.org/hashing-data-structure/"),
        Map.entry("recursion", "https://www.geeksforgeeks.org/recursion/"),
        Map.entry("algorithm", "https://www.geeksforgeeks.org/fundamentals-of-algorithms/"),
        Map.entry("complexity", "https://www.bigocheatsheet.com/"),

        // DBMS
        Map.entry("dbms", "https://www.geeksforgeeks.org/dbms/"),
        Map.entry("sql", "https://www.w3schools.com/sql/"),
        Map.entry("normalization", "https://www.geeksforgeeks.org/normal-forms-in-dbms/"),
        Map.entry("transaction", "https://www.geeksforgeeks.org/transaction-management-in-dbms/"),
        Map.entry("acid", "https://www.geeksforgeeks.org/acid-properties-in-dbms/"),
        Map.entry("indexing", "https://www.geeksforgeeks.org/indexing-in-databases/"),
        Map.entry("joins", "https://www.w3schools.com/sql/sql_join.asp"),

        // OS
        Map.entry("operating system", "https://www.geeksforgeeks.org/operating-systems/"),
        Map.entry("process", "https://www.geeksforgeeks.org/processes-in-linuxunix/"),
        Map.entry("deadlock", "https://www.geeksforgeeks.org/introduction-of-deadlock-in-operating-system/"),
        Map.entry("memory management", "https://www.geeksforgeeks.org/memory-management-in-operating-system/"),
        Map.entry("scheduling", "https://www.geeksforgeeks.org/cpu-scheduling-in-operating-systems/"),
        Map.entry("multithreading", "https://www.geeksforgeeks.org/multithreading-in-java/"),

        // Networking
        Map.entry("networking", "https://www.geeksforgeeks.org/computer-network-tutorials/"),
        Map.entry("http", "https://developer.mozilla.org/en-US/docs/Web/HTTP"),
        Map.entry("tcp", "https://www.geeksforgeeks.org/tcp-ip-model/"),
        Map.entry("dns", "https://www.cloudflare.com/learning/dns/what-is-dns/"),

        // Math
        Map.entry("calculus", "https://www.khanacademy.org/math/calculus-1"),
        Map.entry("linear algebra", "https://www.khanacademy.org/math/linear-algebra"),
        Map.entry("probability", "https://www.khanacademy.org/math/statistics-probability"),
        Map.entry("statistics", "https://www.khanacademy.org/math/statistics-probability"),
        Map.entry("differential", "https://www.khanacademy.org/math/differential-equations"),
        Map.entry("math", "https://www.khanacademy.org/math"),

        // AI / ML
        Map.entry("machine learning", "https://developers.google.com/machine-learning/crash-course"),
        Map.entry("deep learning", "https://www.deeplearning.ai/"),
        Map.entry("neural network", "https://www.3blue1brown.com/topics/neural-networks"),
        Map.entry("ai", "https://www.geeksforgeeks.org/artificial-intelligence/"),
        Map.entry("natural language", "https://www.nltk.org/book/"),

        // Web / Backend
        Map.entry("spring", "https://spring.io/guides"),
        Map.entry("rest", "https://restfulapi.net/"),
        Map.entry("api", "https://developer.mozilla.org/en-US/docs/Learn/JavaScript/Client-side_web_APIs"),
        Map.entry("react", "https://react.dev/learn"),
        Map.entry("javascript", "https://javascript.info/"),
        Map.entry("typescript", "https://www.typescriptlang.org/docs/"),
        Map.entry("python", "https://docs.python.org/3/tutorial/"),
        Map.entry("java", "https://dev.java/learn/"),

        // OOP
        Map.entry("object oriented", "https://www.geeksforgeeks.org/object-oriented-programming-oops-concept-in-java/"),
        Map.entry("design pattern", "https://refactoring.guru/design-patterns"),
        Map.entry("solid", "https://www.digitalocean.com/community/conceptual-articles/s-o-l-i-d-the-first-five-principles-of-object-oriented-design"),

        // Security
        Map.entry("cryptography", "https://www.geeksforgeeks.org/cryptography-and-its-types/"),
        Map.entry("security", "https://owasp.org/www-project-top-ten/")
    );

    /**
     * Returns the best article/documentation URL for the given topic.
     * Falls back to a GeeksForGeeks search if no match found.
     */
    public String getBestArticle(String topic) {
        String lower = topic.toLowerCase();

        for (Map.Entry<String, String> entry : RESOURCE_MAP.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        // Generic fallback: GFG search
        return "https://www.geeksforgeeks.org/?s=" + topic.replace(" ", "+");
    }
}
