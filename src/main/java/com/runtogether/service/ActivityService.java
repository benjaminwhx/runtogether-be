package com.runtogether.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.runtogether.dto.ActivityCreateRequest;
import com.runtogether.dto.ActivityDetailResponse;
import com.runtogether.entity.Activity;
import com.runtogether.entity.Participant;
import com.runtogether.entity.User;
import com.runtogether.mapper.ActivityMapper;
import com.runtogether.mapper.ParticipantMapper;
import com.runtogether.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityMapper activityMapper;
    private final ParticipantMapper participantMapper;
    private final UserMapper userMapper;

    public List<ActivityMapper.ActivityListItem> listActivities(int page, int size) {
        int offset = (page - 1) * size;
        return activityMapper.selectActivityList(offset, size);
    }

    public ActivityDetailResponse getDetail(Long activityId, Long currentUserId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("Activity not found");

        autoUpdateStatus(activity);

        List<Participant> participants = participantMapper.selectList(
                new LambdaQueryWrapper<Participant>().eq(Participant::getActivityId, activityId));

        List<Long> userIds = participants.stream().map(Participant::getUserId).collect(Collectors.toList());
        List<ActivityDetailResponse.ParticipantInfo> participantInfos;
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            participantInfos = users.stream().map(u -> {
                ActivityDetailResponse.ParticipantInfo info = new ActivityDetailResponse.ParticipantInfo();
                info.setUserId(u.getId());
                info.setNickname(u.getNickname());
                info.setAvatarUrl(u.getAvatarUrl());
                return info;
            }).collect(Collectors.toList());
        } else {
            participantInfos = List.of();
        }

        boolean hasJoined = currentUserId != null && participants.stream()
                .anyMatch(p -> p.getUserId().equals(currentUserId));

        ActivityDetailResponse response = new ActivityDetailResponse();
        response.setActivity(activity);
        response.setParticipants(participantInfos);
        response.setHasJoined(hasJoined);
        return response;
    }

    @Transactional
    public Activity create(Long creatorId, ActivityCreateRequest req) {
        Activity activity = new Activity();
        activity.setCreatorId(creatorId);
        activity.setTitle(req.getTitle());
        activity.setActivityDate(LocalDate.parse(req.getActivityDate()));
        activity.setActivityTime(LocalTime.parse(req.getActivityTime()));
        activity.setLocationName(req.getLocationName());
        activity.setLatitude(req.getLatitude());
        activity.setLongitude(req.getLongitude());
        activity.setSignupDeadline(LocalDateTime.parse(req.getSignupDeadline(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        activity.setMaxParticipants(req.getMaxParticipants());
        activity.setDescription(req.getDescription());
        activity.setStatus(0);
        activityMapper.insert(activity);

        Participant p = new Participant();
        p.setActivityId(activity.getId());
        p.setUserId(creatorId);
        participantMapper.insert(p);

        return activity;
    }

    public void updateStatus(Long activityId, Long userId, Integer status) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("Activity not found");
        if (!activity.getCreatorId().equals(userId)) throw new RuntimeException("Only creator can update status");

        activity.setStatus(status);
        activityMapper.updateById(activity);
    }

    @Transactional
    public void join(Long activityId, Long userId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("Activity not found");

        autoUpdateStatus(activity);
        if (activity.getStatus() != 0) throw new RuntimeException("活动不在报名中");
        if (activity.getSignupDeadline().isBefore(LocalDateTime.now())) throw new RuntimeException("已过报名截止时间");

        long count = participantMapper.selectCount(
                new LambdaQueryWrapper<Participant>().eq(Participant::getActivityId, activityId));
        if (count >= activity.getMaxParticipants()) throw new RuntimeException("人数已满");

        long existed = participantMapper.selectCount(
                new LambdaQueryWrapper<Participant>()
                        .eq(Participant::getActivityId, activityId)
                        .eq(Participant::getUserId, userId));
        if (existed > 0) throw new RuntimeException("已经加入");

        Participant p = new Participant();
        p.setActivityId(activityId);
        p.setUserId(userId);
        participantMapper.insert(p);
    }

    public void leave(Long activityId, Long userId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new RuntimeException("Activity not found");
        if (activity.getStatus() != 0) throw new RuntimeException("只有报名中的活动才能退出");
        if (activity.getCreatorId().equals(userId)) throw new RuntimeException("组织者不能退出自己的活动");

        participantMapper.delete(
                new LambdaQueryWrapper<Participant>()
                        .eq(Participant::getActivityId, activityId)
                        .eq(Participant::getUserId, userId));
    }

    public List<ActivityMapper.ActivityListItem> getCreatedByUser(Long userId) {
        return activityMapper.selectByCreatorId(userId);
    }

    public List<ActivityMapper.ActivityListItem> getJoinedByUser(Long userId) {
        return activityMapper.selectJoinedByUserId(userId);
    }

    private void autoUpdateStatus(Activity activity) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime activityStart = LocalDateTime.of(activity.getActivityDate(), activity.getActivityTime());

        int newStatus = activity.getStatus();
        if (activity.getStatus() == 0 && activity.getSignupDeadline().isBefore(now)) {
            newStatus = 1;
        }
        if ((activity.getStatus() == 0 || activity.getStatus() == 1) && activityStart.isBefore(now)) {
            newStatus = 2;
        }
        if (activity.getStatus() == 2 && activityStart.plusHours(6).isBefore(now)) {
            newStatus = 3;
        }

        if (newStatus != activity.getStatus()) {
            activity.setStatus(newStatus);
            activityMapper.updateById(activity);
        }
    }
}
