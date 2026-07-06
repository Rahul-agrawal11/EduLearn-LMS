package com.edulearn.lessonservice.controller;

import com.edulearn.lessonservice.dto.*;
import com.edulearn.lessonservice.security.AuthenticatedUser;
import com.edulearn.lessonservice.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @PostMapping("/{courseId}")
    public LessonResponse addLesson(@PathVariable Long courseId, @Valid @RequestBody LessonCreateRequest request, Authentication
                                     authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        Long instructorId = authenticatedUser.getUserId();

        return lessonService.addLesson(courseId, request, instructorId);
    }

    @PutMapping("/{lessonId}")
    public LessonResponse updateLesson(@PathVariable Long lessonId, @Valid @RequestBody LessonUpdateRequest request, Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        Long instructorId = authenticatedUser.getUserId();

        return lessonService.updateLesson(lessonId, request, instructorId);
    }

    @DeleteMapping("/{lessonId}")
    public String deleteLesson(@PathVariable Long lessonId, Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        Long instructorId = authenticatedUser.getUserId();

        lessonService.deleteLesson(lessonId, instructorId);

        return "Lesson deleted successfully!!!";
    }

    @PutMapping("/{courseId}/reorder")
    public List<LessonResponse> reorderLessons(@PathVariable Long courseId, @RequestBody List<Long> lessonIds, Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        Long instructorId = authenticatedUser.getUserId();

        return lessonService.reorderLessons(courseId, lessonIds, instructorId);
    }

    @PostMapping("/{lessonId}/resources")
    public String addResource(@PathVariable Long lessonId, @Valid @RequestBody ResourceCreateRequest request, Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        Long instructorId = authenticatedUser.getUserId();

        return lessonService.addResource(lessonId, request, instructorId);
    }

    @GetMapping("/course/{courseId}")
    public List<LessonResponse> getLessonsByCourse(@PathVariable Long courseId,
                                                   Authentication authentication) {
        if (authentication == null) {
            return lessonService.getPreviewLessons(courseId);
        }
        return lessonService.getLessonsByCourse(courseId);
    }

    @GetMapping("/{lessonId}")
    public LessonResponse getLessonById(@PathVariable Long lessonId, Authentication authentication) {
        Long requesterId = null;
        String role = null;

        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            requesterId = user.getUserId();
            role = user.getRole();
        }

        return lessonService.getLessonById(lessonId, requesterId, role);
    }

    @GetMapping("/{courseId}/preview")
    public List<LessonResponse> getPreviewLessons(@PathVariable Long courseId) {
        return lessonService.getPreviewLessons(courseId);
    }
}
