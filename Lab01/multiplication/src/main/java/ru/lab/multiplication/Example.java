package ru.lab.multiplication;

import java.util.concurrent.ThreadLocalRandom;

record Example(int left, int right) {
    static Example next() {
        var random = ThreadLocalRandom.current();
        return new Example(random.nextInt(2, 10), random.nextInt(2, 10));
    }

    int product() {
        return left * right;
    }

    String question() {
        return left + " × " + right;
    }

    boolean accepts(String input) {
        return Integer.parseInt(input.strip()) == product();
    }
}
