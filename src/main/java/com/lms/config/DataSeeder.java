package com.lms.config;

import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Lesson;
import com.lms.model.User;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LessonRepository;
import com.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {
    
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    public CommandLineRunner seedDatabase() {
        return args -> {
            // Check if data already exists
            if (userRepository.count() > 0) {
                log.info("Database already contains data. Skipping seeding.");
                return;
            }
            
            log.info("Starting database seeding...");
            
            // Create Users
            User admin = createUser("Admin", "User", "admin@lms.com", User.Role.ADMIN);
            User instructor1 = createUser("John", "Doe", "john.doe@lms.com", User.Role.INSTRUCTOR);
            instructor1.setBio("Experienced software engineer with 10+ years in web development");
            instructor1 = userRepository.save(instructor1);
            
            User instructor2 = createUser("Jane", "Smith", "jane.smith@lms.com", User.Role.INSTRUCTOR);
            instructor2.setBio("Data science expert and machine learning enthusiast");
            instructor2 = userRepository.save(instructor2);
            
            User instructor3 = createUser("Michael", "Johnson", "michael.j@lms.com", User.Role.INSTRUCTOR);
            instructor3.setBio("Creative designer with a passion for user experience");
            instructor3 = userRepository.save(instructor3);
            
            User student1 = createUser("Alice", "Williams", "alice@lms.com", User.Role.STUDENT);
            User student2 = createUser("Bob", "Brown", "bob@lms.com", User.Role.STUDENT);
            User student3 = createUser("Charlie", "Davis", "charlie@lms.com", User.Role.STUDENT);
            
            log.info("Created {} users", userRepository.count());
            
            // Create Courses
            List<Course> courses = new ArrayList<>();
            
            // Course 1: Web Development
            Course webDev = createCourse(
                "Complete Web Development Bootcamp",
                "Learn HTML, CSS, JavaScript, React, Node.js and build real-world projects. This comprehensive course covers everything you need to become a full-stack web developer.",
                "Programming",
                Course.DifficultyLevel.BEGINNER,
                new BigDecimal("49.99"),
                instructor1,
                true,
                40
            );
            webDev.setRequirements("Basic computer skills and willingness to learn");
            webDev.setLearningOutcomes("Build responsive websites, Create REST APIs, Deploy applications to the cloud");
            courses.add(courseRepository.save(webDev));
            
            // Course 2: Python Programming
            Course pythonCourse = createCourse(
                "Python Programming Masterclass",
                "Master Python programming from basics to advanced concepts. Learn data structures, OOP, file handling, and popular libraries like NumPy and Pandas.",
                "Programming",
                Course.DifficultyLevel.BEGINNER,
                BigDecimal.ZERO,
                instructor1,
                true,
                30
            );
            pythonCourse.setRequirements("No prior programming experience required");
            pythonCourse.setLearningOutcomes("Write clean Python code, Work with databases, Automate tasks");
            courses.add(courseRepository.save(pythonCourse));
            
            // Course 3: Data Science
            Course dataScience = createCourse(
                "Data Science and Machine Learning",
                "Dive deep into data science with Python, machine learning algorithms, and real-world data analysis projects.",
                "Data Science",
                Course.DifficultyLevel.INTERMEDIATE,
                new BigDecimal("79.99"),
                instructor2,
                true,
                50
            );
            dataScience.setRequirements("Basic Python knowledge, Statistics fundamentals");
            dataScience.setLearningOutcomes("Analyze complex datasets, Build ML models, Visualize data insights");
            courses.add(courseRepository.save(dataScience));
            
            // Course 4: UI/UX Design
            Course uiuxDesign = createCourse(
                "UI/UX Design Fundamentals",
                "Learn the principles of user interface and user experience design. Create beautiful and functional designs using Figma and Adobe XD.",
                "Design",
                Course.DifficultyLevel.BEGINNER,
                new BigDecimal("39.99"),
                instructor3,
                true,
                25
            );
            uiuxDesign.setRequirements("Creative mindset, Basic computer skills");
            uiuxDesign.setLearningOutcomes("Create wireframes and prototypes, Conduct user research, Design responsive interfaces");
            courses.add(courseRepository.save(uiuxDesign));
            
            // Course 5: Advanced React
            Course reactAdvanced = createCourse(
                "Advanced React Patterns and Best Practices",
                "Take your React skills to the next level with advanced patterns, performance optimization, and testing strategies.",
                "Programming",
                Course.DifficultyLevel.ADVANCED,
                new BigDecimal("59.99"),
                instructor1,
                true,
                35
            );
            reactAdvanced.setRequirements("Solid understanding of React basics, JavaScript ES6+");
            reactAdvanced.setLearningOutcomes("Master React Hooks, Optimize performance, Implement advanced patterns");
            courses.add(courseRepository.save(reactAdvanced));
            
            // Course 6: Digital Marketing
            Course digitalMarketing = createCourse(
                "Digital Marketing Essentials",
                "Learn the fundamentals of digital marketing including SEO, social media marketing, email campaigns, and analytics.",
                "Business",
                Course.DifficultyLevel.BEGINNER,
                new BigDecimal("44.99"),
                instructor3,
                true,
                20
            );
            digitalMarketing.setRequirements("Basic internet knowledge");
            digitalMarketing.setLearningOutcomes("Create marketing strategies, Analyze campaign performance, Grow online presence");
            courses.add(courseRepository.save(digitalMarketing));
            
            log.info("Created {} courses", courses.size());
            
            // Create Lessons for each course
            int totalLessons = 0;
            for (Course course : courses) {
                int lessonCount = createLessonsForCourse(course);
                totalLessons += lessonCount;
            }
            
            log.info("Created {} lessons", totalLessons);
            
            // Create Enrollments
            createEnrollment(student1, courses.get(0), 45, Enrollment.EnrollmentStatus.ACTIVE);
            createEnrollment(student1, courses.get(1), 100, Enrollment.EnrollmentStatus.COMPLETED);
            createEnrollment(student1, courses.get(3), 20, Enrollment.EnrollmentStatus.ACTIVE);
            
            createEnrollment(student2, courses.get(0), 30, Enrollment.EnrollmentStatus.ACTIVE);
            createEnrollment(student2, courses.get(2), 60, Enrollment.EnrollmentStatus.ACTIVE);
            createEnrollment(student2, courses.get(4), 15, Enrollment.EnrollmentStatus.ACTIVE);
            
            createEnrollment(student3, courses.get(1), 80, Enrollment.EnrollmentStatus.ACTIVE);
            createEnrollment(student3, courses.get(3), 100, Enrollment.EnrollmentStatus.COMPLETED);
            createEnrollment(student3, courses.get(5), 40, Enrollment.EnrollmentStatus.ACTIVE);
            
            log.info("Created {} enrollments", enrollmentRepository.count());
            
            log.info("Database seeding completed successfully!");
            log.info("===========================================");
            log.info("Login Credentials:");
            log.info("Admin: admin@lms.com / password123");
            log.info("Instructor: john.doe@lms.com / password123");
            log.info("Student: alice@lms.com / password123");
            log.info("===========================================");
        };
    }
    
    private User createUser(String firstName, String lastName, String email, User.Role role) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("password123"));
        user.setRole(role);
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        return userRepository.save(user);
    }
    
    private Course createCourse(String title, String description, String category, 
                               Course.DifficultyLevel level, BigDecimal price, 
                               User instructor, boolean published, int durationHours) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setCategory(category);
        course.setLevel(level);
        course.setPrice(price);
        course.setInstructor(instructor);
        course.setInstructorId(instructor.getId());
        course.setPublished(published);
        course.setDurationHours(durationHours);
        course.setEnrollmentCount(0);
        course.setThumbnailUrl("https://via.placeholder.com/800x450?text=" + title.substring(0, 20));
        return course;
    }
    
    private int createLessonsForCourse(Course course) {
        List<Lesson> lessons = new ArrayList<>();
        String courseTitle = course.getTitle();
        
        if (courseTitle.contains("Web Development")) {
            lessons.add(createLesson("Introduction to Web Development", course.getId(), 1, Lesson.ContentType.VIDEO, 15));
            lessons.add(createLesson("HTML Basics", course.getId(), 2, Lesson.ContentType.VIDEO, 30));
            lessons.add(createLesson("CSS Fundamentals", course.getId(), 3, Lesson.ContentType.VIDEO, 45));
            lessons.add(createLesson("JavaScript Essentials", course.getId(), 4, Lesson.ContentType.VIDEO, 60));
            lessons.add(createLesson("Building Your First Website", course.getId(), 5, Lesson.ContentType.MIXED, 90));
        } else if (courseTitle.contains("Python")) {
            lessons.add(createLesson("Python Setup and Installation", course.getId(), 1, Lesson.ContentType.VIDEO, 20));
            lessons.add(createLesson("Variables and Data Types", course.getId(), 2, Lesson.ContentType.VIDEO, 25));
            lessons.add(createLesson("Control Flow", course.getId(), 3, Lesson.ContentType.VIDEO, 30));
            lessons.add(createLesson("Functions and Modules", course.getId(), 4, Lesson.ContentType.VIDEO, 40));
        } else if (courseTitle.contains("Data Science")) {
            lessons.add(createLesson("Introduction to Data Science", course.getId(), 1, Lesson.ContentType.VIDEO, 30));
            lessons.add(createLesson("NumPy for Data Analysis", course.getId(), 2, Lesson.ContentType.VIDEO, 45));
            lessons.add(createLesson("Pandas DataFrames", course.getId(), 3, Lesson.ContentType.VIDEO, 50));
            lessons.add(createLesson("Data Visualization", course.getId(), 4, Lesson.ContentType.VIDEO, 40));
        } else {
            lessons.add(createLesson("Course Introduction", course.getId(), 1, Lesson.ContentType.VIDEO, 15));
            lessons.add(createLesson("Core Concepts", course.getId(), 2, Lesson.ContentType.TEXT, 30));
            lessons.add(createLesson("Practical Examples", course.getId(), 3, Lesson.ContentType.MIXED, 45));
        }
        
        lessonRepository.saveAll(lessons);
        
        // Update course with lesson IDs
        course.setLessonIds(lessons.stream().map(Lesson::getId).toList());
        courseRepository.save(course);
        
        return lessons.size();
    }
    
    private Lesson createLesson(String title, String courseId, int orderIndex, 
                               Lesson.ContentType contentType, int durationMinutes) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setDescription("Learn about " + title.toLowerCase() + " in this comprehensive lesson.");
        lesson.setCourseId(courseId);
        lesson.setOrderIndex(orderIndex);
        lesson.setContentType(contentType);
        lesson.setContent("This is the content for " + title + ". It includes detailed explanations, examples, and exercises.");
        lesson.setDurationMinutes(durationMinutes);
        lesson.setPublished(true);
        return lesson;
    }
    
    private void createEnrollment(User student, Course course, int progress, 
                                 Enrollment.EnrollmentStatus status) {
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setStudentId(student.getId());
        enrollment.setCourse(course);
        enrollment.setCourseId(course.getId());
        enrollment.setProgress(progress);
        enrollment.setStatus(status);
        enrollment.setAmountPaid(course.getPrice());
        enrollment.setLastAccessedAt(LocalDateTime.now());
        
        if (status == Enrollment.EnrollmentStatus.COMPLETED) {
            enrollment.setCompletedAt(LocalDateTime.now().minusDays(5));
        }
        
        enrollmentRepository.save(enrollment);
        
        // Update course enrollment count
        course.setEnrollmentCount(course.getEnrollmentCount() + 1);
        courseRepository.save(course);
    }
}