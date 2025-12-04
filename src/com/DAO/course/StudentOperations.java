package com.DAO.course;

import java.util.List;
import com.dto.course.Student;

public interface StudentOperations {
    void addStudent(Student student);
    Student getStudentById(String studentId);
    List<Student> getAllStudents();
}
