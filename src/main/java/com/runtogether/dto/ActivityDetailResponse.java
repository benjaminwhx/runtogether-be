package com.runtogether.dto;

import com.runtogether.entity.Activity;
import lombok.Data;
import java.util.List;

@Data
public class ActivityDetailResponse {
    private Activity activity;
    private List<ParticipantInfo> participants;
    private boolean hasJoined;

    @Data
    public static class ParticipantInfo {
        private Long userId;
        private String nickname;
        private String avatarUrl;
    }
}
