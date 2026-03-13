package com.example.grabber.service;

import com.example.grabber.dto.GrabTaskCreateDTO;
import com.example.grabber.dto.GrabTaskDetailDTO;
import com.example.grabber.entity.GrabTask;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 抢购任务服务接口
 *
 * @author Developer
 * @date 2024-01-01
 */
public interface GrabTaskService {

    /**
     * 创建抢购任务
     *
     * @param dto 任务创建 DTO
     * @return 任务 ID
     */
    Long createTask(GrabTaskCreateDTO dto);

    /**
     * 根据 ID 查询任务
     *
     * @param id 任务 ID
     * @return 任务详情
     */
    GrabTaskDetailDTO getTaskById(Long id);

    /**
     * 查询所有任务
     *
     * @return 任务列表
     */
    List<GrabTaskDetailDTO> getAllTasks();

    /**
     * 分页查询任务
     *
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<GrabTaskDetailDTO> getTasksByPage(int pageNum, int pageSize);

    /**
     * 启动任务
     *
     * @param id 任务 ID
     */
    void startTask(Long id);

    /**
     * 暂停任务
     *
     * @param id 任务 ID
     */
    void pauseTask(Long id);

    /**
     * 恢复任务
     *
     * @param id 任务 ID
     */
    void resumeTask(Long id);

    /**
     * 取消任务
     *
     * @param id 任务 ID
     */
    void cancelTask(Long id);

    /**
     * 删除任务
     *
     * @param id 任务 ID
     */
    void deleteTask(Long id);

    /**
     * 立即执行一次抢购
     *
     * @param dto 任务配置
     * @return 执行结果
     */
    String executeGrab(GrabTaskCreateDTO dto);
}
