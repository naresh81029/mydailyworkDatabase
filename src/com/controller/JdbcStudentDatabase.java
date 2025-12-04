package com.controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.DAO.course.StudentOperations;
import com.dto.course.Student;

import DButil.DBConnectionUtil;

public class JdbcStudentDatabase implements StudentOperations {

    @Override
    public void addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, name) VALUES (?, ?)";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getName());
            ps.executeUpdate();

            System.out.println("Student stored in database.");

        } catch (SQLException e) {
            System.out.println("Error adding student: " + e.getMessage());
        }
    }

    @Override
    public Student getStudentById(String studentId) {
        String sql = "SELECT student_id, name FROM students WHERE student_id = ?";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("student_id");
                    String name = rs.getString("name");
                    return new Student(id, name);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching student: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name FROM students";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("student_id");
                String name = rs.getString("name");
                list.add(new Student(id, name));
            }

        } catch (SQLException e) {
            System.out.println("Error listing students: " + e.getMessage());
        }

        return list;
    }
}
