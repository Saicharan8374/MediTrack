package com.airtribe.learntrack.ui;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.service.StudentService;
import java.util.Scanner;

public class Menu {

    public static void main(String[] args) {

        StudentService studentService = new StudentService();
        CourseService courseService = new CourseService();
        EnrollmentService enrollmentService = new EnrollmentService();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("LearnTrack Menu");
            System.out.println("1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Add Course");
            System.out.println("4. View Courses");
            System.out.println("5. Enroll Student");
            System.out.println("6. View Enrollments by Student");
            System.out.println("0. Exit");

            System.out.print("Choose option: ");
                int choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        System.out.print("First name: ");
                        String fn = sc.nextLine();
                        System.out.print("Last name: ");
                        String ln = sc.nextLine();
                        System.out.print("Batch: ");
                        String batch = sc.nextLine();

                        Student s = studentService.addStudent(fn, ln, batch);
                        System.out.println("Student added with ID: " + s.getId());
                        break;

                    case 2:
                        for (Student st : studentService.listStudents()) {
                            System.out.println(
                                    st.getId() + " | " +
                                            st.getDisplayName() + " | Active: " + st.isActive()
                            );
                        }
                        break;

                    case 3:
                        System.out.print("Course name: ");
                        String cname = sc.nextLine();
                        System.out.print("Description: ");
                        String desc = sc.nextLine();
                        System.out.print("Duration (weeks): ");
                        int weeks = Integer.parseInt(sc.nextLine());

                        Course c = courseService.addCourse(cname, desc, weeks);
                        System.out.println("Course added with ID: " + c.getId());
                        break;

                    case 4:
                        for (Course co : courseService.listCourses()) {
                            System.out.println(
                                    co.getId() + " | " +
                                            co.getCourseName() + " | Active: " + co.isActive()
                            );
                        }
                        break;

                    case 5:
                        System.out.print("Student ID: ");
                        int sid = Integer.parseInt(sc.nextLine());
                        System.out.print("Course ID: ");
                        int cid = Integer.parseInt(sc.nextLine());

                        Enrollment e = enrollmentService.enrollStudent(sid, cid);
                        System.out.println("Enrollment created with ID: " + e.getId());
                        break;

                    case 6:
                        System.out.print("Student ID: ");
                        int stId = Integer.parseInt(sc.nextLine());

                        for (Enrollment en : enrollmentService.getEnrollmentsByStudentId(stId)) {
                            System.out.println(
                                    "EnrollmentId: " + en.getId() +
                                            " CourseId: " + en.getCourseId() +
                                            " Status: " + en.getStatus()
                            );
                        }
                        break;

                    case 0:
                        System.out.println("Exiting LearnTrack...");
                        return;

                    default:
                        System.out.println("Invalid option. Try again.");
                }


        }
    }
}
