package com.lms.service;

import com.lms.model.Course;
import com.lms.model.Enrollment;
import com.lms.model.User;
import com.lms.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentService {
    
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    
    @Transactional
    public Enrollment enrollStudent(User student, Course course) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new IllegalArgumentException("Student is already enrolled in this course");
        }
        
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setStudentId(student.getId());
        enrollment.setCourse(course);
        enrollment.setCourseId(course.getId());
        enrollment.setStatus(Enrollment.EnrollmentStatus.ACTIVE);
        enrollment.setProgress(0);
        enrollment.setAmountPaid(course.getPrice());
        enrollment.setLastAccessedAt(LocalDateTime.now());
        
        log.info("Enrolling student {} in course {}", student.getEmail(), course.getTitle());
        
        // Increment enrollment count
        courseService.incrementEnrollmentCount(course.getId());
        
        return enrollmentRepository.save(enrollment);
    }
    
    @Transactional
    public void updateProgress(String enrollmentId, Integer progress) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        
        enrollment.setProgress(progress);
        enrollment.setLastAccessedAt(LocalDateTime.now());
        
        if (progress >= 100) {
            enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
            log.info("Student {} completed course {}", 
                    enrollment.getStudent().getEmail(), 
                    enrollment.getCourse().getTitle());
        }
        
        enrollmentRepository.save(enrollment);
    }
    
    @Transactional
    public void dropEnrollment(String enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));
        
        enrollment.setStatus(Enrollment.EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);
        log.info("Student {} dropped course {}", 
                enrollment.getStudent().getEmail(), 
                enrollment.getCourse().getTitle());
    }
    
    public Optional<Enrollment> findByStudentAndCourse(User student, Course course) {
        return enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId());
    }
    
    public List<Enrollment> findByStudent(User student) {
        return enrollmentRepository.findByStudentIdOrderByEnrolledAtDesc(student.getId());
    }
    
    public List<Enrollment> findByCourse(Course course) {
        return enrollmentRepository.findByCourseId(course.getId());
    }
    
    public List<Enrollment> findActiveEnrollments(User student) {
        return enrollmentRepository.findByStudentIdAndStatus(student.getId(), Enrollment.EnrollmentStatus.ACTIVE);
    }
    
    public List<Enrollment> findCompletedEnrollments(User student) {
        return enrollmentRepository.findCompletedEnrollmentsByStudentId(student.getId());
    }
    
    public boolean isStudentEnrolled(User student, Course course) {
        return enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId());
    }
    
    public long getCourseEnrollmentCount(Course course) {
        return enrollmentRepository.countByCourseId(course.getId());
    }
    
    public long getStudentEnrollmentCount(User student) {
        return enrollmentRepository.countByStudentId(student.getId());
    }
    
    public Double getCourseAverageProgress(Course course) {
        List<Enrollment> enrollments = enrollmentRepository.findProgressByCourseId(course.getId());
        if (enrollments.isEmpty()) {
            return 0.0;
        }
        return enrollments.stream()
                .mapToInt(Enrollment::getProgress)
                .average()
                .orElse(0.0);
    }
}