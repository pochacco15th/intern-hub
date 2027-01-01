package com.ai.internhub.mapper;

import com.ai.internhub.entity.Resume;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** BaseMapper 已提供单表增删改查和分页，不用手写 SQL */
@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {
}
