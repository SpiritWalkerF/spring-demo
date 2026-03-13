package com.example.grabber.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.grabber.common.result.ResultVO;
import com.example.grabber.dto.GrabTaskCreateDTO;
import com.example.grabber.dto.GrabTaskDetailDTO;
import com.example.grabber.service.GrabTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 抢购任务控制器
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/grab-tasks")
@RequiredArgsConstructor
public class GrabTaskController {

    private final GrabTaskService grabTaskService;

    /**
     * 创建抢购任务
     */
    @PostMapping
    public ResultVO<Long> createTask(@Valid @RequestBody GrabTaskCreateDTO dto) {
        log.info("Creating grab task: {}", dto.getTaskName());
        Long taskId = grabTaskService.createTask(dto);
        return ResultVO.ok("任务创建成功", taskId);
    }

    /**
     * 根据 ID 获取任务详情
     */
    @GetMapping("/{id}")
    public ResultVO<GrabTaskDetailDTO> getTaskById(@PathVariable Long id) {
        log.info("Getting task by id: {}", id);
        GrabTaskDetailDTO task = grabTaskService.getTaskById(id);
        return ResultVO.ok(task);
    }

    /**
     * 获取所有任务列表
     */
    @GetMapping
    public ResultVO<List<GrabTaskDetailDTO>> getAllTasks() {
        log.info("Getting all tasks");
        List<GrabTaskDetailDTO> tasks = grabTaskService.getAllTasks();
        return ResultVO.ok(tasks);
    }

    /**
     * 分页获取任务列表
     */
    @GetMapping("/page")
    public ResultVO<Page<GrabTaskDetailDTO>> getTasksByPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("Getting tasks by page: pageNum={}, pageSize={}", pageNum, pageSize);
        Page<GrabTaskDetailDTO> page = grabTaskService.getTasksByPage(pageNum, pageSize);
        return ResultVO.ok(page);
    }

    /**
     * 启动任务
     */
    @PostMapping("/{id}/start")
    public ResultVO<Void> startTask(@PathVariable Long id) {
        log.info("Starting task: {}", id);
        grabTaskService.startTask(id);
        return ResultVO.ok("任务已启动", null);
    }

    /**
     * 暂停任务
     */
    @PostMapping("/{id}/pause")
    public ResultVO<Void> pauseTask(@PathVariable Long id) {
        log.info("Pausing task: {}", id);
        grabTaskService.pauseTask(id);
        return ResultVO.ok("任务已暂停", null);
    }

    /**
     * 恢复任务
     */
    @PostMapping("/{id}/resume")
    public ResultVO<Void> resumeTask(@PathVariable Long id) {
        log.info("Resuming task: {}", id);
        grabTaskService.resumeTask(id);
        return ResultVO.ok("任务已恢复", null);
    }

    /**
     * 取消任务
     */
    @PostMapping("/{id}/cancel")
    public ResultVO<Void> cancelTask(@PathVariable Long id) {
        log.info("Cancelling task: {}", id);
        grabTaskService.cancelTask(id);
        return ResultVO.ok("任务已取消", null);
    }

    /**
     * 删除任务
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> deleteTask(@PathVariable Long id) {
        log.info("Deleting task: {}", id);
        grabTaskService.deleteTask(id);
        return ResultVO.ok("任务已删除", null);
    }

    /**
     * 立即执行抢购
     */
    @PostMapping("/execute")
    public ResultVO<String> executeGrab(@Valid @RequestBody GrabTaskCreateDTO dto) {
        log.info("Executing immediate grab: {}", dto.getTaskName());
        String result = grabTaskService.executeGrab(dto);
        return ResultVO.ok(result, null);
    }
}
