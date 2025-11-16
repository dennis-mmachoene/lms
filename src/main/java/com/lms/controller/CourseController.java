package com.lms.controller;

import com.lms.model.Course;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseService courseService;
    private final LessonService lessonService;
    private final UserService userService;
    private final EnrollmentService enrollmentService;
    
    @GetMapping("/browse")
    public String browseCourses(@RequestParam(required = false) String category,
                               @RequestParam(required = false) String search,
                               Model model) {
        List<Course> courses;
        
        if (search != null && !search.trim().isEmpty()) {
            courses = courseService.searchCourses(search);
            model.addAttribute("searchQuery", search);
        } else if (category != null && !category.isEmpty()) {
            courses = courseService.findByCategory(category);
            model.addAttribute("selectedCategory", category);
        } else {
            courses = courseService.findAllPublished();
        }
        
        model.addAttribute("courses", courses);
        model.addAttribute("categories", courseService.getAllCategories());
        return "courses/browse";
    }
    
    @GetMapping("/{id}")
    public String viewCourse(@PathVariable String id, 
                            Authentication authentication,
                            Model model) {
        Course course = courseService.findById(id).orElse(null);
        if (course == null) {
            return "error/404";
        }
        
        List<Lesson> lessons = lessonService.findPublishedLessonsByCourseId(course.getId());
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessons);
        
        if (authentication != null) {
            User user = userService.findByEmail(authentication.getName()).orElse(null);
            if (user != null) {
                boolean isEnrolled = enrollmentService.isStudentEnrolled(user, course);
                model.addAttribute("isEnrolled", isEnrolled);
                model.addAttribute("isInstructor", course.getInstructorId().equals(user.getId()));
            }
        }
        
        return "courses/view";
    }
}