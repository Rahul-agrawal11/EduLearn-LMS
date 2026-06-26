package com.edulearn.courseservice.dto.request;

import com.edulearn.courseservice.entity.Level;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseCreateRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private String category;

    @NotNull
    private Level level;

    @NotBlank
    private String language;

    @NotNull
    @Positive
    private BigDecimal price;

    private String thumbnailUrl;
}
