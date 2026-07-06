package com.edulearn.lessonservice.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonResponse {

    private Long lessonId;

    private Long courseId;

    private Integer orderIndex;

    private String title;

    private String contentType;

    private String description;

    private String contentUrl;

    private Integer durationMinutes;

    private Boolean isPreview;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
