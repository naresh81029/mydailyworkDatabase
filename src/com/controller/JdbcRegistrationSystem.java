package com.controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.DAO.course.CourseOperations;
import com.DAO.course.RegistrationOperations;
import com.DAO.course.StudentOperations;
import com.dto.course.Course;
import com.dto.course.Student;

import DButil.DBConnectionUtil;

public class JdbcRegistrationSystem implements RegistrationOperations {

    private CourseOperations courseDb;
    private StudentOperations studentDb;

    public JdbcRegistrationSystem(CourseOperations courseDb, StudentOperations studentDb) {
        this.courseDb = courseDb;
        this.studentDb = studentDb;
    }

    @Override
    public boolean registerStudentToCourse(String studentId, String courseCode) {
        Student student = studentDb.getStudentById(studentId);
        Course course = courseDb.getCourseByCode(courseCode);

        if (student == null || course == null) {
            System.out.println("Student or course not found.");
            return false;
        }

        int enrolledCount = getEnrollmentCount(courseCode);
        if (enrolledCount >= course.getCapacity()) {
            System.out.println("Course is full. Cannot register.");
            return false;
        }

        if (isAlreadyRegistered(studentId, courseCode)) {
            System.out.println("Student already registered in this course.");
            return false;
        }

        String sql = "INSERT INTO registrations (student_id, course_code) VALUES (?, ?)";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            ps.executeUpdate();
            System.out.println("Registration stored in database.");
            return true;

        } catch (SQLException e) {
            System.out.println("Error registering student: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean dropStudentFromCourse(String studentId, String courseCode) {
        if (!isAlreadyRegistered(studentId, courseCode)) {
            System.out.println("Student is not registered in this course.");
            return false;
        }

        String sql = "DELETE FROM registrations WHERE student_id = ? AND course_code = ?";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Course dropped and removed from database.");
                return true;
            } else {
                System.out.println("Failed to drop course.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error dropping course: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Course> getCoursesForStudent(String studentId) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT course_code FROM registrations WHERE student_id = ?";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String courseCode = rs.getString("course_code");
                    Course c = courseDb.getCourseByCode(courseCode);
                    if (c != null) {
                        courses.add(c);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching student courses: " + e.getMessage());
        }

        return courses;
    }

    // ===== Helper methods =====

    private boolean isAlreadyRegistered(String studentId, String courseCode) {
        String sql = "SELECT 1 FROM registrations WHERE student_id = ? AND course_code = ?";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, courseCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Error checking registration: " + e.getMessage());
            return false;
        }
    }

    private int getEnrollmentCount(String courseCode) {
        String sql = "SELECT COUNT(*) AS cnt FROM registrations WHERE course_code = ?";
        int count = 0;

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt("cnt");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error counting enrollments: " + e.getMessage());
        }

        return count;
    }
}
