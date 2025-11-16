package com.lms.dto;

import com.lms.model.Course;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDto {
    
    private String id;
    
    @NotBlank(message = "Course title is required")
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(min = 20, max = 5000, message = "Description must be between 20 and 5000 characters")
    private String description;
    
    private String category;
    
    @NotNull(message = "Difficulty level is required")
    private String level;
    
    private BigDecimal price = BigDecimal.ZERO;
    
    private String thumbnailUrl;
    
    private Boolean published = false;
    
    private Integer durationHours;
    
    private String requirements;
    
    private String learningOutcomes;
    
    private String instructorId;
    
    private String instructorName;
    
    public Course.DifficultyLevel getDifficultyLevel() {
        return Course.DifficultyLevel.valueOf(level.toUpperCase());
    }
}