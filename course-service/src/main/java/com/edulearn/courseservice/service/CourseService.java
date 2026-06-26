package com.edulearn.courseservice.service;

import com.edulearn.courseservice.dto.request.CourseCreateRequest;
import com.edulearn.courseservice.dto.request.CourseStatusUpdateRequest;
import com.edulearn.courseservice.dto.request.CourseUpdateRequest;
import com.edulearn.courseservice.dto.response.CourseResponse;
import com.edulearn.courseservice.entity.CourseStatus;
import com.edulearn.courseservice.entity.Level;

import java.math.BigDecimal;
import java.util.List;

public interface CourseService {

    // Instructor Operations
    CourseResponse createCourse(CourseCreateRequest request, Long instructorId);

    CourseResponse updateCourse(Long courseId, CourseUpdateRequest request, Long instructorId);

    void deleteCourse(Long courseId, Long instructorId, String role);

    CourseResponse submitForApproval(Long courseId, Long instructorId);

    // Admin Operation
    CourseResponse updateCourseStatus(Long courseId, CourseStatusUpdateRequest request);

    List<CourseResponse> getCoursesByStatusForAdmin(CourseStatus status);

    // Public/Student Operations
    List<CourseResponse> getAllPublishedCourses();

    CourseResponse getCourseById(Long courseId, Long requesterId, String role);

    List<CourseResponse> getCourseByCategory(String category);

    List<CourseResponse> getCourseByLevel(Level level);

    List<CourseResponse> searchCourses(String keyword);

    List<CourseResponse> getCoursesByPriceRange(BigDecimal maxPrice);

    // Instructor-specific method
    List<CourseResponse> getMyCourses(Long instructorId);

}
