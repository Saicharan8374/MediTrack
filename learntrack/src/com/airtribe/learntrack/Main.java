package com.airtribe.learntrack;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.service.StudentService;

public class Main {
    public static void main(String[] args) {
        StudentService studentService = new StudentService();

        studentService.addStudent("sai", "charan", "ABC/123");
        studentService.addStudent("kiran", "kumar", "l.sai@charan.com", "lieq/431");

        for (Student s : studentService.listStudents()) {
            System.out.println(s.getDisplayName() + " Active: " + s.isActive());
        }

    }
}
