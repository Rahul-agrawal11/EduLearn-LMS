package com.edulearn.lessonservice.dto;

import com.edulearn.lessonservice.entity.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonCreateRequest {

    @NotNull
    private Integer orderIndex;

    @NotBlank
    private String title;

    @NotNull
    private ContentType contentType;

    @NotBlank
    private String contentUrl;

    private String description;

    private Integer durationMinutes;

    private Boolean isPreview;
}
