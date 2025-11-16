package com.lms.controller;

import com.lms.model.User;
import com.lms.service.CourseService;
import com.lms.service.EnrollmentService;
import com.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {
    
    private final CourseService courseService;
    private final UserService userService;
    private final EnrollmentService enrollmentService;
    
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("courses", courseService.findAllPublished());
        model.addAttribute("categories", courseService.getAllCategories());
        return "home";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        
        if (user.getRole() == User.Role.ADMIN) {
            return "redirect:/admin/dashboard";
        } else if (user.getRole() == User.Role.INSTRUCTOR) {
            return "redirect:/instructor/dashboard";
        } else {
            return "redirect:/student/dashboard";
        }
    }
}