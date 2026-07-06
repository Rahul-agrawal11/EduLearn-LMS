package com.edulearn.lessonservice.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceResponse {

    private Long resourceId;

    private Long lessonId;

    private String name;

    private String fileUrl;

    private String fileType;

    private Long sizeKb;

    private LocalDateTime createdAt;
}
