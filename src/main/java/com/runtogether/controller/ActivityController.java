package com.runtogether.controller;

import com.runtogether.dto.ActivityCreateRequest;
import com.runtogether.dto.ActivityDetailResponse;
import com.runtogether.dto.StatusUpdateRequest;
import com.runtogether.entity.Activity;
import com.runtogether.mapper.ActivityMapper;
import com.runtogether.service.ActivityService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityService activityService;

    @GetMapping
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<ActivityMapper.ActivityListItem> records = activityService.listActivities(page, size);
        return Map.of("records", records);
    }

    @GetMapping("/{id}")
    public ActivityDetailResponse detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return activityService.getDetail(id, userId);
    }

    @PostMapping
    public Activity create(@RequestBody ActivityCreateRequest body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return activityService.create(userId, body);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest body,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            activityService.updateStatus(id, userId, body.getStatus());
            return ResponseEntity.ok(Map.of("message", "success"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<?> join(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            activityService.join(id, userId);
            return ResponseEntity.ok(Map.of("message", "success"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<?> leave(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            activityService.leave(id, userId);
            return ResponseEntity.ok(Map.of("message", "success"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
