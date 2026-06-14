package com.runtogether.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.runtogether.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {
    @Select("SELECT a.*, " +
            "(SELECT COUNT(*) FROM participant p WHERE p.activity_id = a.id) as currentParticipants, " +
            "u.nickname as creatorNickname, u.avatar_url as creatorAvatar " +
            "FROM activity a LEFT JOIN user u ON a.creator_id = u.id " +
            "WHERE a.status IN (0, 1, 2) " +
            "ORDER BY a.activity_date ASC, a.activity_time ASC " +
            "LIMIT #{offset}, #{size}")
    List<ActivityListItem> selectActivityList(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT a.*, " +
            "(SELECT COUNT(*) FROM participant p WHERE p.activity_id = a.id) as currentParticipants, " +
            "u.nickname as creatorNickname, u.avatar_url as creatorAvatar " +
            "FROM activity a LEFT JOIN user u ON a.creator_id = u.id " +
            "WHERE a.creator_id = #{userId} " +
            "ORDER BY a.created_at DESC")
    List<ActivityListItem> selectByCreatorId(@Param("userId") Long userId);

    @Select("SELECT a.*, " +
            "(SELECT COUNT(*) FROM participant p WHERE p.activity_id = a.id) as currentParticipants, " +
            "u.nickname as creatorNickname, u.avatar_url as creatorAvatar " +
            "FROM activity a " +
            "LEFT JOIN user u ON a.creator_id = u.id " +
            "INNER JOIN participant p ON a.id = p.activity_id " +
            "WHERE p.user_id = #{userId} " +
            "ORDER BY a.activity_date ASC")
    List<ActivityListItem> selectJoinedByUserId(@Param("userId") Long userId);

    interface ActivityListItem {
        Long getId();
        Long getCreatorId();
        String getTitle();
        String getActivityDate();
        String getActivityTime();
        String getLocationName();
        Integer getMaxParticipants();
        Integer getStatus();
        Integer getCurrentParticipants();
        String getCreatorNickname();
        String getCreatorAvatar();
    }
}
