package com.ai.internhub.mapper;

import com.ai.internhub.entity.Job;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface JobMapper extends BaseMapper<Job> {

    /**
     * 热门岗位：按有效投递数倒序取前 10。
     * 这种多表统计 BaseMapper 做不了，用注解写一条 SQL。
     */
    @Select("""
            SELECT j.* FROM job j
            LEFT JOIN application a ON a.job_id = j.id AND a.deleted = 0 AND a.status != 'WITHDRAWN'
            WHERE j.deleted = 0 AND j.status = 1
            GROUP BY j.id
            ORDER BY COUNT(a.id) DESC, j.created_at DESC
            LIMIT 10
            """)
    List<Job> selectHotJobs();
}
