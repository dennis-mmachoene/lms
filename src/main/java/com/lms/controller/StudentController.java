package com.lms.controller;

import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.Lesson;
import com.lms.model.User;
import com.lms.service.CourseService;
import com.lms.service.EnrollmentService;
import com.lms.service.LessonService;
import com.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {
    
    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final LessonService lessonService;
    
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User student = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Enrollment> activeEnrollments = enrollmentService.findActiveEnrollments(student);
        List<Enrollment> completedEnrollments = enrollmentService.findCompletedEnrollments(student);
        
        model.addAttribute("student", student);
        model.addAttribute("activeEnrollments", activeEnrollments);
        model.addAttribute("completedEnrollments", completedEnrollments);
        model.addAttribute("totalEnrollments", enrollmentService.getStudentEnrollmentCount(student));
        
        return "student/dashboard";
    }
    
    @PostMapping("/enroll/{courseId}")
    public String enrollInCourse(@PathVariable String courseId,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Course course = courseService.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        try {
            enrollmentService.enrollStudent(student, course);
            redirectAttributes.addFlashAttribute("success", "Successfully enrolled in " + course.getTitle());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/courses/" + courseId;
    }
    
    @GetMapping("/course/{courseId}")
    public String viewEnrolledCourse(@PathVariable String courseId,
                                     Authentication authentication,
                                     Model model) {
        User student = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Course course = courseService.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        Enrollment enrollment = enrollmentService.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Not enrolled in this course"));
        
        List<Lesson> lessons = lessonService.findPublishedLessonsByCourseId(course.getId());
        
        model.addAttribute("course", course);
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("lessons", lessons);
        
        return "student/course-view";
    }
    
    @GetMapping("/lesson/{lessonId}")
    public String viewLesson(@PathVariable String lessonId,
                            Authentication authentication,
                            Model model) {
        User student = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Lesson lesson = lessonService.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
        
        Course course = courseService.findById(lesson.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        Enrollment enrollment = enrollmentService.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Not enrolled in this course"));
        
        List<Lesson> allLessons = lessonService.findPublishedLessonsByCourseId(course.getId());
        
        model.addAttribute("lesson", lesson);
        model.addAttribute("course", course);
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("allLessons", allLessons);
        
        return "student/lesson-view";
    }
    
    @PostMapping("/progress/{enrollmentId}")
    @ResponseBody
    public String updateProgress(@PathVariable String enrollmentId,
                                @RequestParam Integer progress) {
        enrollmentService.updateProgress(enrollmentId, progress);
        return "success";
    }
}