package com.edulearn.courseservice.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {

    private Long courseId;
    private String title;
    private String description;
    private String category;
    private String level;
    private String language;
    private BigDecimal price;
    private String thumbnailUrl;
    private Long instructorId;
    private String status;
    private Integer totalDuration;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
