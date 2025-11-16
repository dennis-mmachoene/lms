package com.lms.repository;

import com.lms.model.Enrollment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends MongoRepository<Enrollment, String> {
    
    Optional<Enrollment> findByStudentIdAndCourseId(String studentId, String courseId);
    
    List<Enrollment> findByStudentId(String studentId);
    
    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(String studentId);
    
    List<Enrollment> findByCourseId(String courseId);
    
    boolean existsByStudentIdAndCourseId(String studentId, String courseId);
    
    List<Enrollment> findByStudentIdAndStatus(String studentId, Enrollment.EnrollmentStatus status);
    
    long countByCourseId(String courseId);
    
    long countByStudentId(String studentId);
    
    @Query("{ 'studentId': ?0, 'progress': { $gte: 100 } }")
    List<Enrollment> findCompletedEnrollmentsByStudentId(String studentId);
    
    @Query(value = "{ 'courseId': ?0 }", fields = "{ 'progress': 1 }")
    List<Enrollment> findProgressByCourseId(String courseId);
}