package com.edulearn.lessonservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {

    private Long courseId;
    private Long instructorId;
    private String status;
}
