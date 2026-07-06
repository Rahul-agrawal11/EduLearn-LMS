package com.edulearn.lessonservice.controller;

import com.edulearn.lessonservice.dto.ResourceResponse;
import com.edulearn.lessonservice.security.AuthenticatedUser;
import com.edulearn.lessonservice.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final LessonService lessonService;

    @DeleteMapping("/{resourceId}")
    public String removeResource(@PathVariable Long resourceId, Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        lessonService.removeResource(resourceId, user.getUserId());
        return "Resource removed successfully!!!";
    }

    @GetMapping("/lesson/{lessonId}")
    public List<ResourceResponse> getResourcesByLesson(@PathVariable Long lessonId) {
        return lessonService.getResourcesByLesson(lessonId);
    }
}