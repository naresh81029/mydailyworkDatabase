package com.controller;

import java.util.List;
import java.util.Scanner;

import com.DAO.course.CourseOperations;
import com.DAO.course.RegistrationOperations;
import com.DAO.course.StudentOperations;
import com.dto.course.Course;
import com.dto.course.Student;

public class RegistrationApplication {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        CourseOperations courseDb = new JdbcCourseDatabase();
        StudentOperations studentDb = new JdbcStudentDatabase();
        RegistrationOperations registrationSystem = new JdbcRegistrationSystem(courseDb, studentDb);

        // Add sample courses once (you can comment this after first run)
        addSampleCourses(courseDb);

        int choice;
        do {
            System.out.println("\n===== STUDENT COURSE REGISTRATION SYSTEM =====");
            System.out.println("1. List all courses (with available slots)");
            System.out.println("2. Add a new student");
            System.out.println("3. Register student for a course");
            System.out.println("4. Drop course for a student");
            System.out.println("5. View student details and registered courses");
            System.out.println("6. List all students");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            while (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine();
            }
            choice = scanner.nextInt();
            scanner.nextLine(); // consume leftover newline

            switch (choice) {
                case 1:
                    listAllCourses(courseDb);
                    break;
                case 2:
                    addNewStudent(scanner, studentDb);
                    break;
                case 3:
                    registerStudent(scanner, registrationSystem);
                    break;
                case 4:
                    dropCourse(scanner, registrationSystem);
                    break;
                case 5:
                    viewStudentDetails(scanner, studentDb, registrationSystem);
                    break;
                case 6:
                    listAllStudents(studentDb, registrationSystem);
                    break;
                case 7:
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1–7.");
            }

        } while (choice != 7);

        scanner.close();
    }

    private static void addSampleCourses(CourseOperations courseDb) {
        courseDb.addCourse(new Course(
                "CS1011",
                "Introduction to Programming",
                "Basics of Java and programming concepts.",
                3,
                "Mon-Wed 10:00-11:00"
        ));

        courseDb.addCourse(new Course(
                "CS1013",
                "Data Structures",
                "Arrays, Lists, Stacks, Queues, Trees.",
                2,
                "Tue-Thu 11:00-12:00"
        ));
    }

    private static void listAllCourses(CourseOperations courseDb) {
        List<Course> courses = courseDb.getAllCourses();
        if (courses.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }

        System.out.println("\n--- Available Courses ---");
        for (Course course : courses) {
            System.out.println("--------------------------------");
            System.out.println(course); // uses toString with available slots
        }
        System.out.println("--------------------------------");
    }

    private static void addNewStudent(Scanner scanner, StudentOperations studentDb) {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        Student existing = studentDb.getStudentById(studentId);
        if (existing != null) {
            System.out.println("Student ID already exists.");
            return;
        }

        Student student = new Student(studentId, name);
        studentDb.addStudent(student);
        System.out.println("Student added successfully.");
    }

    private static void registerStudent(Scanner scanner, RegistrationOperations registrationSystem) {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("Enter course code: ");
        String courseCode = scanner.nextLine().trim();

        registrationSystem.registerStudentToCourse(studentId, courseCode);
    }

    private static void dropCourse(Scanner scanner, RegistrationOperations registrationSystem) {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("Enter course code to drop: ");
        String courseCode = scanner.nextLine().trim();

        registrationSystem.dropStudentFromCourse(studentId, courseCode);
    }

    private static void viewStudentDetails(Scanner scanner,
                                           StudentOperations studentDb,
                                           RegistrationOperations registrationSystem) {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = studentDb.getStudentById(studentId);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("\n--- Student Details ---");
        System.out.println("ID   : " + student.getStudentId());
        System.out.println("Name : " + student.getName());

        List<Course> courses = registrationSystem.getCoursesForStudent(studentId);
        if (courses.isEmpty()) {
            System.out.println("No courses registered for this student.");
        } else {
            System.out.println("\nRegistered Courses:");
            for (Course c : courses) {
                System.out.println("- " + c.getCourseCode() + " : " + c.getTitle());
            }
        }
    }

    private static void listAllStudents(StudentOperations studentDb,
                                        RegistrationOperations registrationSystem) {
        List<Student> students = studentDb.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("\n--- All Students ---");
        for (Student s : students) {
            System.out.println("--------------------------------");
            System.out.println("ID   : " + s.getStudentId());
            System.out.println("Name : " + s.getName());

            List<Course> courses = registrationSystem.getCoursesForStudent(s.getStudentId());
            if (courses.isEmpty()) {
                System.out.println("Courses: None");
            } else {
                System.out.print("Courses: ");
                for (int i = 0; i < courses.size(); i++) {
                    Course c = courses.get(i);
                    System.out.print(c.getCourseCode());
                    if (i < courses.size() - 1) {
                        System.out.print(", ");
                        
                    }
                }
                System.out.println();
            }
        }
        System.out.println("--------------------------------");
    }
}
