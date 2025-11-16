package com.lms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "enrollments")
@CompoundIndex(name = "student_course_idx", def = "{'studentId': 1, 'courseId': 1}", unique = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {
    
    @Id
    private String id;
    
    @DBRef
    private User student;
    
    private String studentId; // Store student ID for queries
    
    @DBRef
    private Course course;
    
    private String courseId; // Store course ID for queries
    
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;
    
    private Integer progress = 0; // 0-100 percentage
    
    private LocalDateTime completedAt;
    
    private BigDecimal amountPaid;
    
    private LocalDateTime lastAccessedAt;
    
    @CreatedDate
    private LocalDateTime enrolledAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    public enum EnrollmentStatus {
        ACTIVE, COMPLETED, DROPPED, SUSPENDED
    }
    
    public boolean isCompleted() {
        return status == EnrollmentStatus.COMPLETED && progress >= 100;
    }
}