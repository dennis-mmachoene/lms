package com.lms.service;

import com.lms.dto.CourseDto;
import com.lms.model.Course;
import com.lms.model.User;
import com.lms.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {
    
    private final CourseRepository courseRepository;
    
    @Transactional
    public Course createCourse(CourseDto courseDto, User instructor) {
        Course course = new Course();
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        course.setCategory(courseDto.getCategory());
        course.setLevel(courseDto.getDifficultyLevel());
        course.setPrice(courseDto.getPrice());
        course.setThumbnailUrl(courseDto.getThumbnailUrl());
        course.setPublished(false);
        course.setDurationHours(courseDto.getDurationHours());
        course.setRequirements(courseDto.getRequirements());
        course.setLearningOutcomes(courseDto.getLearningOutcomes());
        course.setInstructor(instructor);
        course.setInstructorId(instructor.getId());
        course.setEnrollmentCount(0);
        
        log.info("Creating new course: {} by instructor: {}", course.getTitle(), instructor.getEmail());
        return courseRepository.save(course);
    }
    
    @Transactional
    public Course updateCourse(String courseId, CourseDto courseDto) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        course.setCategory(courseDto.getCategory());
        course.setLevel(courseDto.getDifficultyLevel());
        course.setPrice(courseDto.getPrice());
        course.setThumbnailUrl(courseDto.getThumbnailUrl());
        course.setDurationHours(courseDto.getDurationHours());
        course.setRequirements(courseDto.getRequirements());
        course.setLearningOutcomes(courseDto.getLearningOutcomes());
        
        log.info("Updating course: {}", course.getTitle());
        return courseRepository.save(course);
    }
    
    @Transactional
    public void publishCourse(String courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        course.setPublished(true);
        courseRepository.save(course);
        log.info("Published course: {}", course.getTitle());
    }
    
    @Transactional
    public void unpublishCourse(String courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        course.setPublished(false);
        courseRepository.save(course);
        log.info("Unpublished course: {}", course.getTitle());
    }
    
    public Optional<Course> findById(String id) {
        return courseRepository.findById(id);
    }
    
    public List<Course> findAllPublished() {
        return courseRepository.findByPublishedTrue();
    }
    
    public List<Course> findByInstructor(User instructor) {
        return courseRepository.findByInstructorId(instructor.getId());
    }
    
    public List<Course> findByCategory(String category) {
        return courseRepository.findByCategoryAndPublishedTrue(category);
    }
    
    public List<String> getAllCategories() {
        return courseRepository.findDistinctCategories()
                .stream()
                .map(Course::getCategory)
                .distinct()
                .filter(cat -> cat != null && !cat.isEmpty())
                .collect(Collectors.toList());
    }
    
    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchPublishedCourses(keyword);
    }
    
    @Transactional
    public void deleteCourse(String courseId) {
        log.info("Deleting course with ID: {}", courseId);
        courseRepository.deleteById(courseId);
    }
    
    public long getTotalPublishedCourses() {
        return courseRepository.countPublishedCourses();
    }
    
    public long getInstructorCourseCount(User instructor) {
        return courseRepository.countByInstructorId(instructor.getId());
    }
    
    @Transactional
    public void addLessonToCourse(String courseId, String lessonId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        if (!course.getLessonIds().contains(lessonId)) {
            course.getLessonIds().add(lessonId);
            courseRepository.save(course);
        }
    }
    
    @Transactional
    public void incrementEnrollmentCount(String courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        course.setEnrollmentCount(course.getEnrollmentCount() + 1);
        courseRepository.save(course);
    }
}