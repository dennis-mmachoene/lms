package com.lms.service;

import com.lms.dto.LessonDto;
import com.lms.model.Course;
import com.lms.model.Lesson;
import com.lms.repository.CourseRepository;
import com.lms.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LessonService {
    
    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final CourseService courseService;
    
    @Transactional
    public Lesson createLesson(LessonDto lessonDto) {
        Course course = courseRepository.findById(lessonDto.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        
        Lesson lesson = new Lesson();
        lesson.setTitle(lessonDto.getTitle());
        lesson.setDescription(lessonDto.getDescription());
        lesson.setCourseId(course.getId());
        lesson.setOrderIndex(lessonDto.getOrderIndex());
        lesson.setContentType(lessonDto.getContentTypeEnum());
        lesson.setContent(lessonDto.getContent());
        lesson.setVideoUrl(lessonDto.getVideoUrl());
        lesson.setDocumentUrl(lessonDto.getDocumentUrl());
        lesson.setDurationMinutes(lessonDto.getDurationMinutes());
        lesson.setPublished(false);
        
        log.info("Creating lesson: {} for course: {}", lesson.getTitle(), course.getTitle());
        
        Lesson savedLesson = lessonRepository.save(lesson);
        
        // Add lesson ID to course
        courseService.addLessonToCourse(course.getId(), savedLesson.getId());
        
        return savedLesson;
    }
    
    @Transactional
    public Lesson updateLesson(String lessonId, LessonDto lessonDto) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        
        lesson.setTitle(lessonDto.getTitle());
        lesson.setDescription(lessonDto.getDescription());
        lesson.setOrderIndex(lessonDto.getOrderIndex());
        lesson.setContentType(lessonDto.getContentTypeEnum());
        lesson.setContent(lessonDto.getContent());
        lesson.setVideoUrl(lessonDto.getVideoUrl());
        lesson.setDocumentUrl(lessonDto.getDocumentUrl());
        lesson.setDurationMinutes(lessonDto.getDurationMinutes());
        
        log.info("Updating lesson: {}", lesson.getTitle());
        return lessonRepository.save(lesson);
    }
    
    @Transactional
    public void publishLesson(String lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        lesson.setPublished(true);
        lessonRepository.save(lesson);
        log.info("Published lesson: {}", lesson.getTitle());
    }
    
    @Transactional
    public void unpublishLesson(String lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        lesson.setPublished(false);
        lessonRepository.save(lesson);
        log.info("Unpublished lesson: {}", lesson.getTitle());
    }
    
    public Optional<Lesson> findById(String id) {
        return lessonRepository.findById(id);
    }
    
    public List<Lesson> findByCourseId(String courseId) {
        return lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
    }
    
    public List<Lesson> findPublishedLessonsByCourseId(String courseId) {
        return lessonRepository.findByCourseIdAndPublishedTrueOrderByOrderIndexAsc(courseId);
    }
    
    @Transactional
    public void deleteLesson(String lessonId) {
        log.info("Deleting lesson with ID: {}", lessonId);
        lessonRepository.deleteById(lessonId);
    }
    
    public Integer getNextOrderIndex(String courseId) {
        List<Lesson> lessons = lessonRepository.findMaxOrderIndexByCourseId(courseId);
        if (lessons.isEmpty()) {
            return 1;
        }
        return lessons.get(0).getOrderIndex() + 1;
    }
}