package com.edulearn.courseservice.service.impl;

import com.edulearn.courseservice.dto.request.CourseCreateRequest;
import com.edulearn.courseservice.dto.request.CourseStatusUpdateRequest;
import com.edulearn.courseservice.dto.request.CourseUpdateRequest;
import com.edulearn.courseservice.dto.response.CourseResponse;
import com.edulearn.courseservice.entity.Course;
import com.edulearn.courseservice.entity.CourseStatus;
import com.edulearn.courseservice.entity.Level;
import com.edulearn.courseservice.exception.custom.CourseNotFoundException;
import com.edulearn.courseservice.exception.custom.InvalidCourseStatusException;
import com.edulearn.courseservice.exception.custom.UnauthorizedAccessException;
import com.edulearn.courseservice.repository.CourseRepository;
import com.edulearn.courseservice.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;

    @Override
    public CourseResponse createCourse(CourseCreateRequest request, Long instructorId) {

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .language(request.getLanguage())
                .level(request.getLevel())
                .price(request.getPrice())
                .thumbnailUrl(request.getThumbnailUrl())
                .instructorId(instructorId)
                .build();

        Course savedCourse = repository.save(course);

        return mapToResponse(savedCourse);
    }

    @Override
    public CourseResponse updateCourse(Long courseId, CourseUpdateRequest request, Long instructorId) {

        Course course = repository.findById(courseId).orElseThrow(() -> new CourseNotFoundException("Course not found!!!"));

        if(!Objects.equals(instructorId, course.getInstructorId())) {
            throw new UnauthorizedAccessException("You can't update the course!!!");
        }

        if (request.getTitle() != null) {
            course.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            course.setDescription(request.getDescription());
        }

        if(request.getCategory() != null) {
            course.setCategory(request.getCategory());
        }

        if(request.getLevel() != null) {
            course.setLevel(request.getLevel());
        }

        if(request.getLanguage() != null) {
            course.setLanguage(request.getLanguage());
        }

        if(request.getPrice() != null) {
            course.setPrice(request.getPrice());
        }

        if(request.getThumbnailUrl() != null) {
            course.setThumbnailUrl(request.getThumbnailUrl());
        }

        Course updatedCourse = repository.save(course);

        return mapToResponse(updatedCourse);
    }

    @Override
    public void deleteCourse(Long courseId, Long instructorId, String role) {
        Course course = repository.findById(courseId).orElseThrow(() -> new CourseNotFoundException("Course not found!!!"));

        if (!role.equals("ADMIN") && !Objects.equals(course.getInstructorId(), instructorId)) {
            throw new UnauthorizedAccessException("You can't delete the course!!!");
        }

        course.setStatus(CourseStatus.ARCHIVED);
        repository.save(course);
    }

    @Override
    public CourseResponse submitForApproval(Long courseId, Long instructorId) {

        Course course = repository.findById(courseId).orElseThrow(() -> new CourseNotFoundException("Course not found!!!"));

        if(!Objects.equals(instructorId, course.getInstructorId())) {
            throw new UnauthorizedAccessException("You can't update the course!!!");
        }

        if(course.getStatus() != CourseStatus.DRAFT) {
            throw new InvalidCourseStatusException("Course status is invalid!!!");
        }

        course.setStatus(CourseStatus.PENDING_APPROVAL);

        Course savedCourse = repository.save(course);

        return mapToResponse(savedCourse);
    }

    @Override
    public CourseResponse updateCourseStatus(Long courseId, CourseStatusUpdateRequest request) {

        Course course = repository.findById(courseId).orElseThrow(() -> new CourseNotFoundException("Course not found!!!"));

        course.setStatus(request.getStatus());

        Course savedCourse = repository.save(course);

        return mapToResponse(savedCourse);
    }

    @Override
    public List<CourseResponse> getCoursesByStatusForAdmin(CourseStatus status) {

        List<Course> courseList = repository.findByStatus(status);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<CourseResponse> getAllPublishedCourses() {

        List<Course> courseList = repository.findByStatus(CourseStatus.PUBLISHED);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CourseResponse getCourseById(Long courseId, Long requesterId, String role) {

        Course course = repository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException("Course not found!!!"));

        boolean isPublished = course.getStatus() == CourseStatus.PUBLISHED;
        boolean isOwner = Objects.equals(course.getInstructorId(), requesterId);
        boolean isAdmin = "ADMIN".equals(role);

        if (!isPublished && !isOwner && !isAdmin) {
            throw new InvalidCourseStatusException("Course is not published yet!!!");
        }

        return mapToResponse(course);
    }

    @Override
    public List<CourseResponse> getCourseByCategory(String category) {

        List<Course> courseList = repository.findByCategoryAndStatus(category, CourseStatus.PUBLISHED);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<CourseResponse> getCourseByLevel(Level level) {

        List<Course> courseList = repository.findByLevelAndStatus(level, CourseStatus.PUBLISHED);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<CourseResponse> searchCourses(String keyword) {

        List<Course> courseList = repository.searchPublishedCourses(keyword, CourseStatus.PUBLISHED);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<CourseResponse> getCoursesByPriceRange(BigDecimal maxPrice) {
        List<Course> courseList = repository.findByPriceLessThanEqualAndStatus(maxPrice, CourseStatus.PUBLISHED);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<CourseResponse> getMyCourses(Long instructorId) {

        List<Course> courseList = repository.findByInstructorId(instructorId);

        return courseList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private CourseResponse mapToResponse(Course course) {
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .category(course.getCategory())
                .level(course.getLevel().name())
                .language(course.getLanguage())
                .price(course.getPrice())
                .thumbnailUrl(course.getThumbnailUrl())
                .instructorId(course.getInstructorId())
                .status(course.getStatus().name())
                .totalDuration(course.getTotalDuration())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }
}
