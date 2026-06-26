package com.edulearn.courseservice.dto.request;

import com.edulearn.courseservice.entity.Level;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseUpdateRequest {

    private String title;
    private String description;
    private String category;
    private Level level;
    private String language;
    private BigDecimal price;
    private String thumbnailUrl;
}
