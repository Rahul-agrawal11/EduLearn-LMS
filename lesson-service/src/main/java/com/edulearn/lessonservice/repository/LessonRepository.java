package com.edulearn.lessonservice.repository;

import com.edulearn.lessonservice.entity.ContentType;
import com.edulearn.lessonservice.entity.Lesson;
import com.edulearn.lessonservice.entity.LessonStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseId(Long courseId);

    List<Lesson> findByCourseIdOrderByOrderIndex(Long courseId);

    List<Lesson> findByCourseIdAndStatusOrderByOrderIndex(Long courseId, LessonStatus status);

    List<Lesson> findByContentType(ContentType contentType);

    int countByCourseId(Long CourseId);

    boolean existsByCourseIdAndOrderIndex(Long courseId, Integer orderIndex);

    List<Lesson> findByCourseIdAndIsPreview(Long courseId, Boolean isPreview);

    List<Lesson> findByCourseIdAndIsPreviewAndStatus(Long courseId, Boolean isPreview, LessonStatus status);
}
