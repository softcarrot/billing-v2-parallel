package org.billing_v2.logic;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * Runs a task with 1, 2, 4 and 8 threads and prints timing metrics to the console.
 */
public final class ThreadBenchmark {

    private static final int[] THREAD_OPTIONS = {1, 2, 4, 8};
    private static final int DEFAULT_THREAD_COUNT = 4;

    private ThreadBenchmark() {
    }

    public static <T> T run(String label, Supplier<T> task) {
        Map<Integer, Long> times = new LinkedHashMap<>();
        T result = null;

        for (int threadCount : THREAD_OPTIONS) {
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            long start = System.nanoTime();
            try {
                T current = CompletableFuture.supplyAsync(task::get, executor).join();
                long elapsedMs = (System.nanoTime() - start) / 1_000_000;
                times.put(threadCount, elapsedMs);
                if (threadCount == DEFAULT_THREAD_COUNT) {
                    result = current;
                }
            } finally {
                executor.shutdown();
            }
        }

        print(label, times);
        return result;
    }

    public static void print(String label, Map<Integer, Long> times) {
        long timeWithoutThreads = times.getOrDefault(1, 1L);

        System.out.println("\n=== " + label + " ===");
        System.out.printf(
                Locale.US,
                "Tiempo sin hilos (1 hilo): %d ms%n%n",
                timeWithoutThreads
        );
        System.out.printf("%-8s %-12s %-20s %-8s%n",
                "#Hilos", "Tiempo(ms)", "Tiempo sin hilos(ms)", "Speedup");

        for (Map.Entry<Integer, Long> entry : times.entrySet()) {
            double speedup = (double) timeWithoutThreads / Math.max(1L, entry.getValue());
            System.out.printf(
                    Locale.US,
                    "%-8d %-12d %-20d %.4f%n",
                    entry.getKey(),
                    entry.getValue(),
                    timeWithoutThreads,
                    speedup
            );
        }
    }
}
