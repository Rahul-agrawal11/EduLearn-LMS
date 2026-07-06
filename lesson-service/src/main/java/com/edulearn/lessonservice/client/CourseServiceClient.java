package com.edulearn.lessonservice.client;

import com.edulearn.lessonservice.dto.CourseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service", configuration = FeignClientConfig.class)
public interface CourseServiceClient {

    @GetMapping("/api/courses/{id}")
    CourseResponse getCourseById(@PathVariable("id") Long id);
}
