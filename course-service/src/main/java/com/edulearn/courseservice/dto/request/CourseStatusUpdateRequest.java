package com.edulearn.courseservice.dto.request;

import com.edulearn.courseservice.entity.CourseStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseStatusUpdateRequest {

    @NotNull
    private CourseStatus status;
}
