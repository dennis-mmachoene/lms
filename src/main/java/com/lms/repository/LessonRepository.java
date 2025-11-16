package com.lms.repository;

import com.lms.model.Lesson;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends MongoRepository<Lesson, String> {
    
    List<Lesson> findByCourseIdOrderByOrderIndexAsc(String courseId);
    
    List<Lesson> findByCourseIdAndPublishedTrueOrderByOrderIndexAsc(String courseId);
    
    long countByCourseId(String courseId);
    
    @Query(value = "{ 'courseId': ?0 }", fields = "{ 'orderIndex': 1 }", sort = "{ 'orderIndex': -1 }")
    List<Lesson> findMaxOrderIndexByCourseId(String courseId);
}