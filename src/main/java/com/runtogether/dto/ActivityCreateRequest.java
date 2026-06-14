package com.runtogether.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ActivityCreateRequest {
    private String title;
    private String activityDate;
    private String activityTime;
    private String locationName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String signupDeadline;
    private Integer maxParticipants;
    private String description;
}
