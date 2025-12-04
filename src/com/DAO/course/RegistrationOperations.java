package com.DAO.course;

import java.util.List;
import com.dto.course.Course;

public interface RegistrationOperations {
    boolean registerStudentToCourse(String studentId, String courseCode);
    boolean dropStudentFromCourse(String studentId, String courseCode);
    List<Course> getCoursesForStudent(String studentId);
}
