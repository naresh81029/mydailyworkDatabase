package com.dto.course;

import java.util.HashSet;
import java.util.Set;

public class Student {

    private String studentId;
    private String name;
    private Set<String> registeredCourseCodes;

    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.registeredCourseCodes = new HashSet<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public Set<String> getRegisteredCourseCodes() {
        return registeredCourseCodes;
    }

    public boolean addCourse(String courseCode) {
        return registeredCourseCodes.add(courseCode);
    }

    public boolean removeCourse(String courseCode) {
        return registeredCourseCodes.remove(courseCode);
    }

    @Override
    public String toString() {
        return "Student ID: " + studentId +
                "\nName     : " + name +
                "\nRegistered Courses (local cache): " + registeredCourseCodes;
    }
}
