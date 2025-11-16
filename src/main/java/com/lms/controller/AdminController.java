package com.lms.controller;

import com.lms.model.User;
import com.lms.service.CourseService;
import com.lms.service.EnrollmentService;
import com.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User admin = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        long totalStudents = userService.getTotalStudents();
        long totalInstructors = userService.getTotalInstructors();
        long totalCourses = courseService.getTotalPublishedCourses();
        
        model.addAttribute("admin", admin);
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalInstructors", totalInstructors);
        model.addAttribute("totalCourses", totalCourses);
        model.addAttribute("recentCourses", courseService.findAllPublished());
        
        return "admin/dashboard";
    }
    
    @GetMapping("/users")
    public String manageUsers(@RequestParam(required = false) String search, Model model) {
        List<User> users;
        
        if (search != null && !search.trim().isEmpty()) {
            users = userService.searchUsers(search);
            model.addAttribute("searchQuery", search);
        } else {
            users = userService.findAll();
        }
        
        model.addAttribute("users", users);
        return "admin/users";
    }
    
    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable String id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        
        if (user.getRole() == User.Role.STUDENT) {
            model.addAttribute("enrollments", enrollmentService.findByStudent(user));
        } else if (user.getRole() == User.Role.INSTRUCTOR) {
            model.addAttribute("courses", courseService.findByInstructor(user));
        }
        
        return "admin/user-detail";
    }
    
    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable String id, RedirectAttributes redirectAttributes) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setEnabled(!user.getEnabled());
        userService.updateUser(user);
        
        String status = user.getEnabled() ? "enabled" : "disabled";
        redirectAttributes.addFlashAttribute("success", "User " + status + " successfully!");
        
        return "redirect:/admin/users/" + id;
    }
    
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable String id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
        return "redirect:/admin/users";
    }
    
    @GetMapping("/courses")
    public String manageCourses(Model model) {
        model.addAttribute("courses", courseService.findAllPublished());
        return "admin/courses";
    }
}