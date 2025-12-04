package com.example.repository;

import com.example.model.Student;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class StudentFileRepository {

    private final ObjectMapper mapper = new ObjectMapper();

    public void saveStudents(List<Student> students, File file) throws IOException {
        file.getParentFile().mkdirs();
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, students);
    }

    public List<Student> loadStudents(File file) throws IOException {
        return mapper.readValue(file,
                mapper.getTypeFactory().constructCollectionType(List.class, Student.class));
    }
}
