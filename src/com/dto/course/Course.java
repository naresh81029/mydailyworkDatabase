package com.dto.course;

import java.util.ArrayList;
import java.util.List;

public class Course {

    private String courseCode;
    private String title;
    private String description;
    private int capacity;
    private String schedule; // e.g., "Mon-Wed 10:00-11:00"
    private List<String> registeredStudentIds;

    public Course(String courseCode, String title, String description, int capacity, String schedule) {
        this.courseCode = courseCode;
        this.title = title;
        this.description = description;
        this.capacity = capacity;
        this.schedule = schedule;
        this.registeredStudentIds = new ArrayList<>();
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getSchedule() {
        return schedule;
    }

    public List<String> getRegisteredStudentIds() {
        return registeredStudentIds;
    }

    public int getEnrolledCount() {
        return registeredStudentIds.size();
    }

    public int getAvailableSlots() {
        return capacity - getEnrolledCount();
    }

    public boolean isFull() {
        return getEnrolledCount() >= capacity;
    }

    // Used when loading from DB or registering
    public boolean addStudent(String studentId) {
        if (isFull()) {
            return false;
        }
        if (!registeredStudentIds.contains(studentId)) {
            registeredStudentIds.add(studentId);
            return true;
        }
        return false;
    }

    public boolean removeStudent(String studentId) {
        return registeredStudentIds.remove(studentId);
    }

    @Override
    public String toString() {
        return "Course Code: " + courseCode +
                "\nTitle      : " + title +
                "\nDescription: " + description +
                "\nSchedule   : " + schedule +
                "\nCapacity   : " + capacity +
                "\nEnrolled   : " + getEnrolledCount() +
                "\nAvailable  : " + getAvailableSlots();
    }
}
