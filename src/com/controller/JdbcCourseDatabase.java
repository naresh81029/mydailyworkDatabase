package com.controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.DAO.course.CourseOperations;
import com.dto.course.Course;

import DButil.DBConnectionUtil;

public class JdbcCourseDatabase implements CourseOperations {

    @Override
    public void addCourse(Course course) {
        String sql = "INSERT INTO courses (course_code, title, description, capacity, schedule) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getTitle());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCapacity());
            ps.setString(5, course.getSchedule());

            ps.executeUpdate();
            System.out.println("Course added to database.");

        } catch (SQLException e) {
            System.out.println("Error adding course: " + e.getMessage());
        }
    }

    @Override
    public Course getCourseByCode(String courseCode) {
        String sql = "SELECT course_code, title, description, capacity, schedule FROM courses WHERE course_code = ?";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String code = rs.getString("course_code");
                    String title = rs.getString("title");
                    String desc = rs.getString("description");
                    int capacity = rs.getInt("capacity");
                    String schedule = rs.getString("schedule");

                    Course course = new Course(code, title, desc, capacity, schedule);
                    loadRegisteredStudents(course, conn);
                    return course;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching course: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT course_code, title, description, capacity, schedule FROM courses";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String code = rs.getString("course_code");
                String title = rs.getString("title");
                String desc = rs.getString("description");
                int capacity = rs.getInt("capacity");
                String schedule = rs.getString("schedule");

                Course course = new Course(code, title, desc, capacity, schedule);
                loadRegisteredStudents(course, conn);
                list.add(course);
            }

        } catch (SQLException e) {
            System.out.println("Error listing courses: " + e.getMessage());
        }

        return list;
    }

    // Load registered student IDs into Course from registrations table
    private void loadRegisteredStudents(Course course, Connection conn) {
        String sql = "SELECT student_id FROM registrations WHERE course_code = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseCode());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    // this just reflects current DB state in the DTO
                    course.addStudent(studentId);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading registered students: " + e.getMessage());
        }
    }
}
