package com.edulearn.lessonservice.service;

import com.edulearn.lessonservice.dto.*;

import java.util.List;

public interface LessonService {

    // Instructor Operations
    LessonResponse addLesson(Long courseId, LessonCreateRequest request, Long instructorId);

    LessonResponse updateLesson(Long lessonId, LessonUpdateRequest request, Long instructorId);

    void deleteLesson(Long lessonId, Long instructorId);

    List<LessonResponse> reorderLessons(Long courseId, List<Long> lessonIds, Long instructorId);

    String addResource(Long lessonId, ResourceCreateRequest request, Long instructorId);

    void removeResource(Long resourceId, Long instructorId);

    // Public Operations
    List<LessonResponse> getLessonsByCourse(Long courseId);

    LessonResponse getLessonById(Long lessonId, Long requesterId, String role);

    List<LessonResponse> getPreviewLessons(Long courseId);

    List<ResourceResponse> getResourcesByLesson(Long lessonId);
}
