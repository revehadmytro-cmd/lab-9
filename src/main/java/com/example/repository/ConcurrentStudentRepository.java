package com.example.repository;

import com.example.model.Student;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public class ConcurrentStudentRepository {

    private static final Logger logger = Logger.getLogger(ConcurrentStudentRepository.class.getName());

    private final List<Student> students = Collections.synchronizedList(new ArrayList<>());

    public void addAll(List<Student> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        logger.info(() -> "Adding " + list.size() + " students to repository");
        students.addAll(list);
    }

    public List<Student> getAll() {
        synchronized (students) {
            return new ArrayList<>(students);
        }
    }

    public int size() {
        return students.size();
    }
}
