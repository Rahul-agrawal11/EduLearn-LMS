package com.edulearn.lessonservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String fileUrl;

    private String fileType;

    private Long sizeKb;
}
