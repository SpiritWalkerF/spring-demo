package com.example.grabber.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.grabber.entity.GrabTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 抢购任务 Mapper 接口
 *
 * @author Developer
 * @date 2024-01-01
 */
@Mapper
public interface GrabTaskMapper extends BaseMapper<GrabTask> {
}
