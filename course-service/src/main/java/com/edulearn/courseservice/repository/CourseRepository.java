package com.edulearn.courseservice.repository;

import com.edulearn.courseservice.entity.Course;
import com.edulearn.courseservice.entity.CourseStatus;
import com.edulearn.courseservice.entity.Level;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByTitle(String title);

    List<Course> findByInstructorId(Long id);

    List<Course> findByStatus(CourseStatus status);

    List<Course> findByCategoryAndStatus(String category, CourseStatus status);

    List<Course> findByLevelAndStatus(Level level, CourseStatus status);

    List<Course> findByPriceLessThanEqualAndStatus(BigDecimal price, CourseStatus status);

    @Query("SELECT c FROM Course c WHERE c.status = :status " +
            "AND (LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Course> searchPublishedCourses(@Param("keyword") String keyword,
                                        @Param("status") CourseStatus status);

}