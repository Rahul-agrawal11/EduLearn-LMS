package com.edulearn.courseservice.controller;

import com.edulearn.courseservice.dto.request.CourseCreateRequest;
import com.edulearn.courseservice.dto.request.CourseStatusUpdateRequest;
import com.edulearn.courseservice.dto.request.CourseUpdateRequest;
import com.edulearn.courseservice.dto.response.CourseResponse;
import com.edulearn.courseservice.entity.CourseStatus;
import com.edulearn.courseservice.entity.Level;
import com.edulearn.courseservice.security.AuthenticatedUser;
import com.edulearn.courseservice.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController{

    private final CourseService service;

    @PostMapping
    public CourseResponse createCourse(@Valid @RequestBody CourseCreateRequest request, Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        Long instructorId = user.getUserId();

        return service.createCourse(request, instructorId);
    }

    @PutMapping("/{courseId}")
    public CourseResponse updateResponse(@PathVariable Long courseId, @Valid @RequestBody CourseUpdateRequest request, Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        Long instructorId = user.getUserId();

        return service.updateCourse(courseId, request, instructorId);
    }

    @DeleteMapping("/{courseId}")
    public String deleteCourse(@PathVariable Long courseId, Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        Long instructorId = user.getUserId();
        String role = user.getRole();
        service.deleteCourse(courseId, instructorId, role);

        return "Course deleted successfully!!!";
    }

    @PutMapping("/{courseId}/submit")
    public CourseResponse submitForApproval(@PathVariable Long courseId, Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        Long instructorId = user.getUserId();
        return service.submitForApproval(courseId, instructorId);
    }

    @PutMapping("/{courseId}/status")
    public CourseResponse updateCourseStatus(@PathVariable Long courseId, @Valid @RequestBody CourseStatusUpdateRequest request) {
        return service.updateCourseStatus(courseId, request);
    }

    @GetMapping
    public List<CourseResponse> getAllPublishedCourses() {
        return service.getAllPublishedCourses();
    }

    @GetMapping("/{courseId}")
    public CourseResponse getCourseById(@PathVariable Long courseId, Authentication authentication) {

        Long requesterId = null;
        String role = null;

        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            requesterId = user.getUserId();
            role = user.getRole();
        }

        return service.getCourseById(courseId, requesterId, role);
    }

    @GetMapping("/category/{category}")
    public List<CourseResponse> getCourseByCategory(@PathVariable String category) {
        return service.getCourseByCategory(category);
    }

    @GetMapping("/level/{level}")
    public List<CourseResponse> getCourseByLevel(@PathVariable Level level) {
        return service.getCourseByLevel(level);
    }

    @GetMapping("/search")
    public List<CourseResponse> searchCourses(@RequestParam String keyword) {
        return service.searchCourses(keyword);
    }

    @GetMapping("/price")
    public List<CourseResponse> getCourseByPriceRange(@RequestParam BigDecimal maxPrice) {
        return service.getCoursesByPriceRange(maxPrice);
    }

    @GetMapping("/my-courses")
    public List<CourseResponse> getMyCourses(Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        Long instructorId = user.getUserId();

        return service.getMyCourses(instructorId);
    }

    @GetMapping("/admin")
    public List<CourseResponse> getCoursesByStatusForAdmin(@RequestParam CourseStatus status) {
        return service.getCoursesByStatusForAdmin(status);
    }
}
