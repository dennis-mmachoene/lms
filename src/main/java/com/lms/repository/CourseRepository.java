package com.lms.repository;

import com.lms.model.Course;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends MongoRepository<Course, String> {
    
    List<Course> findByPublishedTrue();
    
    List<Course> findByInstructorId(String instructorId);
    
    List<Course> findByInstructorIdAndPublished(String instructorId, Boolean published);
    
    List<Course> findByCategory(String category);
    
    List<Course> findByCategoryAndPublishedTrue(String category);
    
    @Query(value = "{ 'published': true, 'category': { $ne: null } }", fields = "{ 'category': 1 }")
    List<Course> findDistinctCategories();
    
    @Query("{ 'published': true, $or: [ " +
           "{ 'title': { $regex: ?0, $options: 'i' } }, " +
           "{ 'description': { $regex: ?0, $options: 'i' } } ] }")
    List<Course> searchPublishedCourses(String keyword);
    
    @Query(value = "{ 'published': true }", count = true)
    long countPublishedCourses();
    
    long countByInstructorId(String instructorId);
}