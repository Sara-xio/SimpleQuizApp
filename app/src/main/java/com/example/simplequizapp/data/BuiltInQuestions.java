package com.example.simplequizapp.data;

import com.example.simplequizapp.model.Question;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Provides built-in practice questions across 7 core categories.
 */
public final class BuiltInQuestions {

    public static final String CATEGORY_ALL = "All Topics";
    public static final String CATEGORY_CUSTOM = "Custom Questions";

    public static final String CAT_GK = "General Knowledge";
    public static final String CAT_CF = "Computer Fundamentals";
    public static final String CAT_PROG = "Programming";
    public static final String CAT_JAVA = "Java";
    public static final String CAT_ANDROID = "Android Development";
    public static final String CAT_NET = "Networking";
    public static final String CAT_OS = "Operating Systems";

    public static final String[] CATEGORIES = {
            CAT_GK,
            CAT_CF,
            CAT_PROG,
            CAT_JAVA,
            CAT_ANDROID,
            CAT_NET,
            CAT_OS
    };

    public static final String[] DIFFICULTIES = {"Easy", "Medium", "Hard"};

    private BuiltInQuestions() {
        // Utility class
    }

    /**
     * Returns all 21 built-in practice questions.
     */
    public static List<Question> getAll() {
        List<Question> list = new ArrayList<>();

        // 1. General Knowledge (3)
        list.add(q("gk_1",
                "What is the capital of France?",
                "Paris", "London", "Berlin", "Madrid", 0,
                "Paris is the capital and largest city of France.",
                CAT_GK, "Easy"));

        list.add(q("gk_2",
                "Which planet is known as the Red Planet?",
                "Venus", "Mars", "Jupiter", "Saturn", 1,
                "Mars appears reddish due to iron oxide (rust) on its surface.",
                CAT_GK, "Easy"));

        list.add(q("gk_3",
                "Who wrote the play 'Romeo and Juliet'?",
                "Charles Dickens", "Mark Twain", "William Shakespeare", "Jane Austen", 2,
                "William Shakespeare wrote Romeo and Juliet around 1595.",
                CAT_GK, "Easy"));

        // 2. Computer Fundamentals (3)
        list.add(q("cf_1",
                "What does CPU stand for?",
                "Central Processing Unit", "Computer Personal Unit", "Central Program Utility", "Core Processing Unit", 0,
                "CPU stands for Central Processing Unit, the primary component that executes instructions.",
                CAT_CF, "Easy"));

        list.add(q("cf_2",
                "How many bits make one byte?",
                "4 bits", "8 bits", "16 bits", "32 bits", 1,
                "One byte consists of 8 bits and can represent 256 distinct values.",
                CAT_CF, "Easy"));

        list.add(q("cf_3",
                "Which type of memory is volatile and loses data when power is turned off?",
                "ROM", "SSD", "RAM", "Hard Disk", 2,
                "RAM (Random Access Memory) is volatile memory used for active program data.",
                CAT_CF, "Medium"));

        // 3. Programming (3)
        list.add(q("prog_1",
                "Which data structure follows the LIFO (Last-In, First-Out) principle?",
                "Queue", "Stack", "Linked List", "Hash Table", 1,
                "A Stack removes the most recently added element first (LIFO).",
                CAT_PROG, "Easy"));

        list.add(q("prog_2",
                "What is the time complexity of binary search on a sorted array of size n?",
                "O(n)", "O(n^2)", "O(log n)", "O(1)", 2,
                "Binary search halves the search range each step, giving O(log n) complexity.",
                CAT_PROG, "Medium"));

        list.add(q("prog_3",
                "In programming, what is recursion?",
                "A loop that never terminates", "A function calling itself", "Sorting data in place", "Allocating memory dynamically", 1,
                "Recursion occurs when a function calls itself to solve smaller subproblems.",
                CAT_PROG, "Medium"));

        // 4. Java (3)
        list.add(q("java_1",
                "Which keyword is used to inherit a class in Java?",
                "implements", "extends", "inherits", "super", 1,
                "In Java, a subclass uses the 'extends' keyword to inherit from a superclass.",
                CAT_JAVA, "Easy"));

        list.add(q("java_2",
                "What is the default value of a boolean variable in a Java class?",
                "true", "false", "null", "0", 1,
                "Class-level boolean fields in Java default to false.",
                CAT_JAVA, "Easy"));

        list.add(q("java_3",
                "Which collection in Java does NOT allow duplicate elements?",
                "ArrayList", "LinkedList", "HashSet", "Vector", 2,
                "HashSet implements the Set interface and guarantees unique elements.",
                CAT_JAVA, "Medium"));

        // 5. Android Development (3)
        list.add(q("and_1",
                "Which XML file declares the app's components, permissions, and launcher activity?",
                "activity_main.xml", "strings.xml", "AndroidManifest.xml", "build.gradle", 2,
                "AndroidManifest.xml describes essential app metadata, activities, and permissions.",
                CAT_ANDROID, "Easy"));

        list.add(q("and_2",
                "Which method is called first when an Android Activity is created?",
                "onStart()", "onResume()", "onCreate()", "onPause()", 2,
                "onCreate() initializes the activity, sets the layout, and binds views.",
                CAT_ANDROID, "Easy"));

        list.add(q("and_3",
                "Which component is used in Android to navigate between Activities or pass data?",
                "Bundle", "Intent", "Adapter", "Toast", 1,
                "An Intent is a messaging object used to start Activities, Services, or Broadcasts.",
                CAT_ANDROID, "Medium"));

        // 6. Networking (3)
        list.add(q("net_1",
                "What does HTTP stand for?",
                "HyperText Transfer Protocol", "High Transmission Text Process", "Hyperlink Transport Protocol", "Host Transfer Text Protocol", 0,
                "HTTP stands for HyperText Transfer Protocol, the foundation of web data communication.",
                CAT_NET, "Easy"));

        list.add(q("net_2",
                "Which protocol translates domain names like google.com into IP addresses?",
                "DHCP", "FTP", "DNS", "SMTP", 2,
                "DNS (Domain Name System) resolves human-readable domain names to IP addresses.",
                CAT_NET, "Easy"));

        list.add(q("net_3",
                "Which port number is the standard default for HTTPS traffic?",
                "21", "80", "443", "8080", 2,
                "HTTPS uses port 443 by default for encrypted TLS/SSL web traffic.",
                CAT_NET, "Medium"));

        // 7. Operating Systems (3)
        list.add(q("os_1",
                "What is the core component of an operating system that manages hardware and processes?",
                "Shell", "Kernel", "Compiler", "BIOS", 1,
                "The kernel is the central part of an OS managing CPU, memory, and device I/O.",
                CAT_OS, "Easy"));

        list.add(q("os_2",
                "What situation occurs when two or more processes wait indefinitely for resources held by each other?",
                "Paging", "Deadlock", "Thrashing", "Scheduling", 1,
                "A deadlock happens when processes form a circular wait for locked resources.",
                CAT_OS, "Medium"));

        list.add(q("os_3",
                "Which CPU scheduling algorithm assigns the CPU to the process that arrives first?",
                "Round Robin", "Shortest Job First", "First-Come, First-Served", "Priority Scheduling", 2,
                "FCFS (First-Come, First-Served) executes processes strictly in order of arrival.",
                CAT_OS, "Medium"));

        return list;
    }

    private static Question q(String id,
                              String text,
                              String optA,
                              String optB,
                              String optC,
                              String optD,
                              int correctIndex,
                              String explanation,
                              String category,
                              String difficulty) {
        return new Question(
                id,
                text,
                Arrays.asList(optA, optB, optC, optD),
                correctIndex,
                explanation,
                category,
                difficulty,
                false
        );
    }
}
