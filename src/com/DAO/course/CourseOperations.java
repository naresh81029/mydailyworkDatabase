package com.DAO.course;

import java.util.List;
import com.dto.course.Course;

public interface CourseOperations {
    void addCourse(Course course);
    Course getCourseByCode(String courseCode);
    List<Course> getAllCourses();
}
