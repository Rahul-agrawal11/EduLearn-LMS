package com.edulearn.lessonservice.dto;

import com.edulearn.lessonservice.entity.ContentType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonUpdateRequest {

    private String title;

    private ContentType contentType;

    private String contentUrl;

    private String description;

    private Integer durationMinutes;

    private Boolean isPreview;
}
