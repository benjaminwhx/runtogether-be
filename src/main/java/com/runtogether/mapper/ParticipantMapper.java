package com.runtogether.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.runtogether.entity.Participant;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ParticipantMapper extends BaseMapper<Participant> {
}
