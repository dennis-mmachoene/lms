package com.lms.controller;

import com.lms.dto.CourseDto;
import com.lms.dto.LessonDto;
import com.lms.model.Course;
import com.lms.model.Lesson;
import com.lms.model.User;
import com.lms.service.CourseService;
import com.lms.service.EnrollmentService;
import com.lms.service.LessonService;
import com.lms.service.StorageService;
import com.lms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/instructor")
@RequiredArgsConstructor
public class InstructorController {
    
    private final UserService userService;
    private final CourseService courseService;
    private final LessonService lessonService;
    private final EnrollmentService enrollmentService;
    private final StorageService storageService;
    
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User instructor = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Course> courses = courseService.findByInstructor(instructor);
        
        model.addAttribute("instructor", instructor);
        model.addAttribute("courses", courses);
        model.addAttribute("totalCourses", courses.size());
        
        return "instructor/dashboard";
    }
    
    @GetMapping("/courses/new")
    public String showCreateCourseForm(Model model) {
        model.addAttribute("course", new CourseDto());
        return "instructor/course-form";
    }
    
    @PostMapping("/courses/new")
    public String createCourse(@Valid @ModelAttribute("course") CourseDto courseDto,
                              BindingResult bindingResult,
                              @RequestParam(required = false) MultipartFile thumbnail,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            return "instructor/course-form";
        }
        
        User instructor = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        try {
            if (thumbnail != null && !thumbnail.isEmpty()) {
                String thumbnailUrl = storageService.uploadFile(thumbnail, "thumbnails");
                courseDto.setThumbnailUrl(thumbnailUrl);
            }
            
            Course course = courseService.createCourse(courseDto, instructor);
            redirectAttributes.addFlashAttribute("success", "Course created successfully!");
            return "redirect:/instructor/courses/" + course.getId();
        } catch (IOException e) {
            bindingResult.reject("error.course", "Failed to create course: " + e.getMessage());
            return "instructor/course-form";
        }
    }
    
    @GetMapping("/courses/{id}")
    public String viewCourse(@PathVariable String id, 
                            Authentication authentication,
                            Model model) {
        User instructor = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Course course = courseService.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        if (!course.getInstructor().getId().equals(instructor.getId())) {
            return "error/403";
        }
        
        List<Lesson> lessons = lessonService.findByCourseId(course.getId());
        long enrollmentCount = enrollmentService.getCourseEnrollmentCount(course);
        
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessons);
        model.addAttribute("enrollmentCount", enrollmentCount);
        
        return "instructor/course-detail";
    }
    
    @GetMapping("/courses/{id}/edit")
    public String showEditCourseForm(@PathVariable String id,
                                     Authentication authentication,
                                     Model model) {
        User instructor = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Course course = courseService.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        if (!course.getInstructor().getId().equals(instructor.getId())) {
            return "error/403";
        }
        
        CourseDto courseDto = new CourseDto();
        courseDto.setId(course.getId());
        courseDto.setTitle(course.getTitle());
        courseDto.setDescription(course.getDescription());
        courseDto.setCategory(course.getCategory());
        courseDto.setLevel(course.getLevel().name());
        courseDto.setPrice(course.getPrice());
        courseDto.setThumbnailUrl(course.getThumbnailUrl());
        courseDto.setPublished(course.getPublished());
        courseDto.setDurationHours(course.getDurationHours());
        courseDto.setRequirements(course.getRequirements());
        courseDto.setLearningOutcomes(course.getLearningOutcomes());
        
        model.addAttribute("course", courseDto);
        model.addAttribute("editing", true);
        
        return "instructor/course-form";
    }
    
    @PostMapping("/courses/{id}/edit")
    public String updateCourse(@PathVariable String id,
                              @Valid @ModelAttribute("course") CourseDto courseDto,
                              BindingResult bindingResult,
                              @RequestParam(required = false) MultipartFile thumbnail,
                              RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            return "instructor/course-form";
        }
        
        try {
            if (thumbnail != null && !thumbnail.isEmpty()) {
                String thumbnailUrl = storageService.uploadFile(thumbnail, "thumbnails");
                courseDto.setThumbnailUrl(thumbnailUrl);
            }
            
            courseService.updateCourse(id, courseDto);
            redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
            return "redirect:/instructor/courses/" + id;
        } catch (IOException e) {
            bindingResult.reject("error.course", "Failed to update course: " + e.getMessage());
            return "instructor/course-form";
        }
    }
    
    @PostMapping("/courses/{id}/publish")
    public String publishCourse(@PathVariable String id, RedirectAttributes redirectAttributes) {
        courseService.publishCourse(id);
        redirectAttributes.addFlashAttribute("success", "Course published successfully!");
        return "redirect:/instructor/courses/" + id;
    }
    
    @PostMapping("/courses/{id}/unpublish")
    public String unpublishCourse(@PathVariable String id, RedirectAttributes redirectAttributes) {
        courseService.unpublishCourse(id);
        redirectAttributes.addFlashAttribute("success", "Course unpublished successfully!");
        return "redirect:/instructor/courses/" + id;
    }
    
    @GetMapping("/courses/{courseId}/lessons/new")
    public String showCreateLessonForm(@PathVariable String courseId, Model model) {
        Course course = courseService.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        LessonDto lessonDto = new LessonDto();
        lessonDto.setCourseId(courseId);
        lessonDto.setOrderIndex(lessonService.getNextOrderIndex(course.getId()));
        
        model.addAttribute("lesson", lessonDto);
        model.addAttribute("course", course);
        
        return "instructor/lesson-form";
    }
    
    @PostMapping("/courses/{courseId}/lessons/new")
    public String createLesson(@PathVariable String courseId,
                              @Valid @ModelAttribute("lesson") LessonDto lessonDto,
                              BindingResult bindingResult,
                              @RequestParam(required = false) MultipartFile video,
                              @RequestParam(required = false) MultipartFile document,
                              RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            return "instructor/lesson-form";
        }
        
        try {
            if (video != null && !video.isEmpty()) {
                String videoUrl = storageService.uploadFile(video, "videos");
                lessonDto.setVideoUrl(videoUrl);
            }
            
            if (document != null && !document.isEmpty()) {
                String documentUrl = storageService.uploadFile(document, "documents");
                lessonDto.setDocumentUrl(documentUrl);
            }
            
            lessonService.createLesson(lessonDto);
            redirectAttributes.addFlashAttribute("success", "Lesson created successfully!");
            return "redirect:/instructor/courses/" + courseId;
        } catch (IOException e) {
            bindingResult.reject("error.lesson", "Failed to create lesson: " + e.getMessage());
            return "instructor/lesson-form";
        }
    }
    
    @PostMapping("/lessons/{id}/publish")
    public String publishLesson(@PathVariable String id, 
                               @RequestParam String courseId,
                               RedirectAttributes redirectAttributes) {
        lessonService.publishLesson(id);
        redirectAttributes.addFlashAttribute("success", "Lesson published successfully!");
        return "redirect:/instructor/courses/" + courseId;
    }
    
    @PostMapping("/lessons/{id}/delete")
    public String deleteLesson(@PathVariable String id,
                              @RequestParam String courseId,
                              RedirectAttributes redirectAttributes) {
        lessonService.deleteLesson(id);
        redirectAttributes.addFlashAttribute("success", "Lesson deleted successfully!");
        return "redirect:/instructor/courses/" + courseId;
    }
}