package com.example.service;

import com.example.model.Student;
import com.example.repository.ConcurrentStudentRepository;

import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataProcessor {

    private static final Logger logger = Logger.getLogger(DataProcessor.class.getName());

    private final ConcurrentStudentRepository repository;

    public DataProcessor(ConcurrentStudentRepository repository) {
        this.repository = repository;
    }

    public long countByFacultyParallelStream(String faculty) {
        logger.info("Starting countByFacultyParallelStream for faculty: " + faculty);
        long start = System.nanoTime();
        long count = repository.getAll().parallelStream()
                .filter(s -> faculty.equals(s.getFaculty()))
                .count();
        long end = System.nanoTime();
        logger.info("Finished countByFacultyParallelStream in " + (end - start) / 1_000_000 + " ms");
        return count;
    }

    public long countByFacultyExecutor(String faculty, ExecutorService executor) throws InterruptedException, ExecutionException {
        logger.info("Starting countByFacultyExecutor for faculty: " + faculty);
        List<Student> all = repository.getAll();
        int cores = Runtime.getRuntime().availableProcessors();
        int chunkSize = Math.max(1, all.size() / cores);

        Callable<Long> taskTemplate = null; // just to show type

        List<Callable<Long>> tasks = new java.util.ArrayList<>();
        for (int i = 0; i < all.size(); i += chunkSize) {
            int from = i;
            int to = Math.min(all.size(), i + chunkSize);
            tasks.add(() -> {
                long c = 0;
                for (int j = from; j < to; j++) {
                    Student s = all.get(j);
                    if (faculty.equals(s.getFaculty())) {
                        c++;
                    }
                }
                return c;
            });
        }

        long start = System.nanoTime();
        List<Future<Long>> futures = executor.invokeAll(tasks);
        long total = 0;
        for (Future<Long> f : futures) {
            total += f.get();
        }
        long end = System.nanoTime();
        logger.info("Finished countByFacultyExecutor in " + (end - start) / 1_000_000 + " ms");
        return total;
    }

    public long countByFacultyCompletableFuture(String faculty) throws ExecutionException, InterruptedException {
        logger.info("Starting countByFacultyCompletableFuture for faculty: " + faculty);
        List<Student> all = repository.getAll();
        int cores = Runtime.getRuntime().availableProcessors();
        int chunkSize = Math.max(1, all.size() / cores);
        java.util.List<CompletableFuture<Long>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < all.size(); i += chunkSize) {
            int from = i;
            int to = Math.min(all.size(), i + chunkSize);
            CompletableFuture<Long> future = CompletableFuture.supplyAsync(() -> {
                long c = 0;
                for (int j = from; j < to; j++) {
                    Student s = all.get(j);
                    if (faculty.equals(s.getFaculty())) {
                        c++;
                    }
                }
                return c;
            }).exceptionally(ex -> {
                logger.log(Level.SEVERE, "Error in CompletableFuture chunk", ex);
                return 0L;
            });
            futures.add(future);
        }

        long start = System.nanoTime();
        CompletableFuture<Void> allOf = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        CompletableFuture<Long> result = allOf.thenApply(v -> futures.stream()
                .map(CompletableFuture::join)
                .reduce(0L, Long::sum));
        long total = result.get();
        long end = System.nanoTime();
        logger.info("Finished countByFacultyCompletableFuture in " + (end - start) / 1_000_000 + " ms");
        return total;
    }
}
