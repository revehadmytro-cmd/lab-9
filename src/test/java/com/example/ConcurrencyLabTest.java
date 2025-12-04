package com.example;

import com.example.repository.ConcurrentStudentRepository;
import com.example.repository.StudentFileRepository;
import com.example.model.Student;
import com.example.service.DataProcessor;
import com.example.service.ParallelLoader;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

public class ConcurrencyLabTest {

    @Test
    void testParallelLoadingFillsRepository() throws IOException {
        // prepare small test file
        StudentFileRepository fileRepo = new StudentFileRepository();
        File file = new File("build/tmp/testdata/students_test.json");
        file.getParentFile().mkdirs();
        List<Student> demo = java.util.List.of(
                new Student("A", "B", "ЧНУ", "Матфак", "+380951111111", "311 Б", 20),
                new Student("C", "D", "ЧНУ", "Фізфак", "+380952222222", "312 А", 21)
        );
        fileRepo.saveStudents(demo, file);

        ConcurrentStudentRepository repo = new ConcurrentStudentRepository();
        ParallelLoader loader = new ParallelLoader();
        loader.loadFilesInParallel(repo, java.util.List.of(file));

        assertEquals(2, repo.size());
    }

    @Test
    void testDifferentApproachesReturnSameResult() throws IOException, ExecutionException, InterruptedException {
        // prepare data
        StudentFileRepository fileRepo = new StudentFileRepository();
        File file = new File("build/tmp/testdata/students_multi.json");
        file.getParentFile().mkdirs();
        List<Student> demo = java.util.List.of(
                new Student("A", "B", "ЧНУ", "Матфак", "+380951111111", "311 Б", 20),
                new Student("C", "D", "ЧНУ", "Матфак", "+380952222222", "312 А", 21),
                new Student("E", "F", "ЧНУ", "Фізфак", "+380953333333", "313 В", 22)
        );
        fileRepo.saveStudents(demo, file);

        ConcurrentStudentRepository repo = new ConcurrentStudentRepository();
        ParallelLoader loader = new ParallelLoader();
        loader.loadFilesInParallel(repo, java.util.List.of(file));

        DataProcessor processor = new DataProcessor(repo);
        String faculty = "Матфак";

        long p = processor.countByFacultyParallelStream(faculty);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        long e = processor.countByFacultyExecutor(faculty, executor);
        executor.shutdown();

        long c = processor.countByFacultyCompletableFuture(faculty);

        assertEquals(p, e);
        assertEquals(p, c);
    }
}
