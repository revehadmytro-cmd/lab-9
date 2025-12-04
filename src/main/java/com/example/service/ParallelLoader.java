package com.example.service;

import com.example.model.Student;
import com.example.repository.ConcurrentStudentRepository;
import com.example.repository.StudentFileRepository;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ParallelLoader {

    private static final Logger logger = Logger.getLogger(ParallelLoader.class.getName());

    private final StudentFileRepository fileRepository = new StudentFileRepository();

    public void loadFilesInParallel(ConcurrentStudentRepository repository, List<File> files) {
        logger.info("Starting parallel loading from " + files.size() + " files");

        List<CompletableFuture<Void>> futures = files.stream()
                .map(file -> CompletableFuture
                        .supplyAsync(() -> {
                            try {
                                logger.info("Loading from file " + file.getName());
                                return fileRepository.loadStudents(file);
                            } catch (IOException e) {
                                logger.log(Level.SEVERE, "Error loading file " + file.getName(), e);
                                return java.util.Collections.<Student>emptyList();
                            }
                        })
                        .thenAccept(repository::addAll))
                .toList();

        CompletableFuture<Void> all = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        all.join();

        logger.info("Finished parallel loading. Repository size: " + repository.size());
    }
}
