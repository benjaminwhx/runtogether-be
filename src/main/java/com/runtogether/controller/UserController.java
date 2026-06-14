package com.runtogether.controller;

import com.runtogether.dto.LoginRequest;
import com.runtogether.dto.ProfileUpdateRequest;
import com.runtogether.entity.User;
import com.runtogether.mapper.ActivityMapper;
import com.runtogether.service.ActivityService;
import com.runtogether.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final ActivityService activityService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        return userService.login(request.getCode());
    }

    @PutMapping("/profile")
    public User updateProfile(HttpServletRequest request, @RequestBody ProfileUpdateRequest body) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.updateProfile(userId, body.getNickname(), body.getAvatarUrl());
    }

    @GetMapping("/activities/created")
    public List<ActivityMapper.ActivityListItem> myCreated(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return activityService.getCreatedByUser(userId);
    }

    @GetMapping("/activities/joined")
    public List<ActivityMapper.ActivityListItem> myJoined(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return activityService.getJoinedByUser(userId);
    }
}
