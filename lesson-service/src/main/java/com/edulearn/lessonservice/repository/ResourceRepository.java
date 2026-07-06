package com.edulearn.lessonservice.repository;

import com.edulearn.lessonservice.entity.Lesson;
import com.edulearn.lessonservice.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

    List<Resource> findByLesson(Lesson lesson);

    List<Resource> findByLessonLessonId(Long lessonId);
}
