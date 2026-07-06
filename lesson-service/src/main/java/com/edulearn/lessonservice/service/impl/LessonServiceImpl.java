package com.edulearn.lessonservice.service.impl;

import com.edulearn.lessonservice.client.CourseServiceClient;
import com.edulearn.lessonservice.dto.*;
import com.edulearn.lessonservice.entity.Lesson;
import com.edulearn.lessonservice.entity.LessonStatus;
import com.edulearn.lessonservice.entity.Resource;
import com.edulearn.lessonservice.exception.custom.*;
import com.edulearn.lessonservice.repository.LessonRepository;
import com.edulearn.lessonservice.repository.ResourceRepository;
import com.edulearn.lessonservice.service.LessonService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final ResourceRepository resourceRepository;
    private final CourseServiceClient courseServiceClient;

    @Override
    public LessonResponse addLesson(Long courseId, LessonCreateRequest request, Long instructorId) {

        verifyInstructorOwnership(instructorId, courseId);

        if (lessonRepository.existsByCourseIdAndOrderIndex(courseId, request.getOrderIndex())) {
            throw new InvalidLessonOrderException("Invalid lesson order!");
        }

        Lesson savedLesson = lessonRepository.save(
                Lesson.builder()
                        .courseId(courseId)
                        .orderIndex(request.getOrderIndex())
                        .title(request.getTitle())
                        .contentType(request.getContentType())
                        .description(request.getDescription())
                        .contentUrl(request.getContentUrl())
                        .durationMinutes(request.getDurationMinutes())
                        .build()
        );

        return mapToResponse(savedLesson);
    }

    @Override
    public LessonResponse updateLesson(Long lessonId, LessonUpdateRequest request, Long instructorId) {

        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(() -> new LessonNotFoundException("Lesson not found with id: " + lessonId));

        verifyInstructorOwnership(instructorId, lesson.getCourseId());

        if(request.getTitle() != null) {
            lesson.setTitle(request.getTitle());
        }

        if(request.getDescription() != null) {
            lesson.setDescription(request.getDescription());
        }

        if(request.getContentUrl() != null) {
            lesson.setContentUrl(request.getContentUrl());
        }

        if(request.getContentType() != null) {
            lesson.setContentType(request.getContentType());
        }

        if(request.getDurationMinutes() != null) {
            lesson.setDurationMinutes(request.getDurationMinutes());
        }

        if (request.getIsPreview() != null) {
            lesson.setIsPreview(request.getIsPreview());
        }

        Lesson updatedLesson = lessonRepository.save(lesson);

        return mapToResponse(updatedLesson);
    }

    @Override
    public void deleteLesson(Long lessonId, Long instructorId) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(() -> new LessonNotFoundException("Lesson not found with id: " + lessonId));
        verifyInstructorOwnership(instructorId, lesson.getCourseId());
        lesson.setStatus(LessonStatus.ARCHIVED);
        lessonRepository.save(lesson);
    }

    @Override
    @Transactional
    public List<LessonResponse> reorderLessons(Long courseId, List<Long> lessonIds, Long instructorId) {
        verifyInstructorOwnership(instructorId, courseId);

        List<Lesson> reorderedLessons = new ArrayList<>();

        for (int i = 0; i < lessonIds.size(); i++) {
            Long lessonId = lessonIds.get(i);  // actual lessonId from the list
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new LessonNotFoundException("Lesson not found: " + lessonId));
            lesson.setOrderIndex(i + 1);  // position in list = new orderIndex
            reorderedLessons.add(lessonRepository.save(lesson));
        }

        return reorderedLessons.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public String addResource(Long lessonId, ResourceCreateRequest request, Long instructorId) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(() -> new LessonNotFoundException("Lesson not found with id: " + lessonId));
        verifyInstructorOwnership(instructorId, lesson.getCourseId());
        Resource resource = Resource.builder()
                .lesson(lesson)
                .name(request.getName())
                .sizeKb(request.getSizeKb())
                .fileUrl(request.getFileUrl())
                .fileType(request.getFileType())
                .build();
        Resource savedResource = resourceRepository.save(resource);
        return "Resource added successfully!!!";
    }

    @Override
    public void removeResource(Long resourceId, Long instructorId) {
        Resource resource  = resourceRepository.findById(resourceId).orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + resourceId));
        verifyInstructorOwnership(instructorId, resource.getLesson().getCourseId());
        resourceRepository.delete(resource);
    }

    @Override
    public List<LessonResponse> getLessonsByCourse(Long courseId) {
        List<Lesson> lessonList = lessonRepository.findByCourseIdAndStatusOrderByOrderIndex(courseId, LessonStatus.ACTIVE);
        return lessonList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public LessonResponse getLessonById(Long lessonId, Long requesterId, String role) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(() -> new LessonNotFoundException("Lesson not found with id: " + lessonId));
        if (lesson.getStatus() == LessonStatus.ARCHIVED) {
            throw new LessonNotFoundException("Lesson not found with id: " + lessonId);
        }
        if (lesson.getIsPreview()) {
            return mapToResponse(lesson);
        } else {
            if (requesterId == null) {
                throw new UnauthorizedAccessException("Sign Up is required!!!");
            }
            switch (role) {
                case "INSTRUCTOR" -> {
                    verifyInstructorOwnership(requesterId, lesson.getCourseId());
                    return mapToResponse(lesson);
                }
                case "ADMIN" -> {
                    return mapToResponse(lesson);
                }
                case "STUDENT" -> {
                    return mapToResponse(lesson);
                }
                default -> throw new UnauthorizedAccessException("Access denied!");
            }
        }
    }

    @Override
    public List<LessonResponse> getPreviewLessons(Long courseId) {
        List<Lesson> lessonList = lessonRepository.findByCourseIdAndIsPreviewAndStatus(courseId, true, LessonStatus.ACTIVE);
        return lessonList.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ResourceResponse> getResourcesByLesson(Long lessonId) {
        if (!lessonRepository.existsById(lessonId)) {
            throw new LessonNotFoundException("Lesson not found with id: " + lessonId);
        }
        return resourceRepository.findByLessonLessonId(lessonId).stream()
                .map(this::mapToResourceResponse)
                .toList();
    }

    private CourseResponse fetchCourseOrThrow(Long courseId) {
        try {
            return courseServiceClient.getCourseById(courseId);
        } catch (FeignException.NotFound e) {
            throw new CourseNotFoundException("Course not found with id: " + courseId);
        }
    }

    private void verifyInstructorOwnership(Long instructorId, Long courseId) {
        CourseResponse course = fetchCourseOrThrow(courseId);
        if (!Objects.equals(instructorId, course.getInstructorId())) {
            throw new UnauthorizedAccessException("You don't have access to this course!");
        }
    }

    private LessonResponse mapToResponse(Lesson lesson) {
        return LessonResponse.builder()
                .lessonId(lesson.getLessonId())
                .contentType(lesson.getContentType().name())
                .orderIndex(lesson.getOrderIndex())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .courseId(lesson.getCourseId())
                .description(lesson.getDescription())
                .durationMinutes(lesson.getDurationMinutes())
                .isPreview(lesson.getIsPreview())
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .build();
    }

    private ResourceResponse mapToResourceResponse(Resource resource) {
        return ResourceResponse.builder()
                .resourceId(resource.getResourceId())
                .name(resource.getName())
                .lessonId(resource.getLesson().getLessonId())
                .sizeKb(resource.getSizeKb())
                .fileUrl(resource.getFileUrl())
                .fileType(resource.getFileType())
                .createdAt(resource.getCreatedAt())
                .build();
    }
}
