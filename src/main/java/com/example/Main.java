package com.example;

import com.example.model.Student;
import com.example.repository.ConcurrentStudentRepository;
import com.example.repository.StudentFileRepository;
import com.example.service.DataProcessor;
import com.example.service.ParallelLoader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) throws IOException, ExecutionException, InterruptedException {
        configureLogging();

        // 1) Prepare demo data files (simulate results of Lab 7)
        List<File> files = prepareDemoFiles();

        // 2) Parallel load into thread-safe repository
        ConcurrentStudentRepository repository = new ConcurrentStudentRepository();
        ParallelLoader loader = new ParallelLoader();
        loader.loadFilesInParallel(repository, files);

        logger.info("Total students loaded: " + repository.size());

        // 3) Process data with different approaches
        DataProcessor processor = new DataProcessor(repository);
        String faculty = "Матфак";

        long countParallelStream = processor.countByFacultyParallelStream(faculty);

        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        long countExecutor = processor.countByFacultyExecutor(faculty, executor);
        executor.shutdown();

        long countCompletable = processor.countByFacultyCompletableFuture(faculty);

        System.out.println("Count by faculty '" + faculty + "':");
        System.out.println("  parallelStream: " + countParallelStream);
        System.out.println("  ExecutorService: " + countExecutor);
        System.out.println("  CompletableFuture: " + countCompletable);
    }

    private static void configureLogging() {
        Logger root = Logger.getLogger("");
        root.setLevel(Level.INFO);
        for (var h : root.getHandlers()) {
            if (h instanceof ConsoleHandler) {
                h.setLevel(Level.INFO);
            }
        }
    }

    private static List<File> prepareDemoFiles() throws IOException {
        List<File> files = new ArrayList<>();
        StudentFileRepository fileRepository = new StudentFileRepository();

        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        Random random = new Random(42);
        String[] faculties = {"Матфак", "Фізфак", "Інформатика"};
        String[] groups = {"311 Б", "312 А", "313 В"};

        for (int i = 1; i <= 3; i++) {
            List<Student> students = new ArrayList<>();
            for (int j = 0; j < 50; j++) {
                String firstName = "Name" + i + "_" + j;
                String lastName = "Surname" + i + "_" + j;
                String faculty = faculties[random.nextInt(faculties.length)];
                String group = groups[random.nextInt(groups.length)];
                String phone = "+38095" + (1000000 + random.nextInt(8999999));
                int age = 17 + random.nextInt(10);
                students.add(new Student(firstName, lastName, "ЧНУ", faculty, phone, group, age));
            }
            File file = new File(dir, "students" + i + ".json");
            fileRepository.saveStudents(students, file);
            files.add(file);
        }

        logger.info("Prepared demo files in folder 'data'");
        return files;
    }
}
