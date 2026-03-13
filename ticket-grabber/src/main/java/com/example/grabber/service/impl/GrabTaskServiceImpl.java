package com.example.grabber.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.grabber.dto.GrabTaskCreateDTO;
import com.example.grabber.dto.GrabTaskDetailDTO;
import com.example.grabber.entity.GrabTask;
import com.example.grabber.entity.GrabBuyer;
import com.example.grabber.enums.BizErrEnum;
import com.example.grabber.enums.GrabTaskStatusEnum;
import com.example.grabber.common.exception.BizException;
import com.example.grabber.mapper.GrabTaskMapper;
import com.example.grabber.mapper.GrabBuyerMapper;
import com.example.grabber.service.GrabStrategy;
import com.example.grabber.service.GrabStrategyManager;
import com.example.grabber.service.GrabTaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 抢购任务服务实现类
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GrabTaskServiceImpl implements GrabTaskService {

    private final GrabTaskMapper grabTaskMapper;
    private final GrabBuyerMapper grabBuyerMapper;
    private final GrabStrategyManager grabStrategyManager;
    private final ObjectMapper objectMapper;

    /**
     * 运行中的任务集合（用于并发控制）
     */
    private final Map<Long, Boolean> runningTasks = new ConcurrentHashMap<>();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTask(GrabTaskCreateDTO dto) {
        log.info("Creating grab task: {}", dto.getTaskName());

        GrabTask task = new GrabTask();
        task.setTaskName(dto.getTaskName());
        task.setTaskType(dto.getTaskType());
        task.setTargetUrl(dto.getTargetUrl());
        task.setGrabTime(dto.getGrabTime());
        task.setStatus(GrabTaskStatusEnum.PENDING.getCode());

        // 构建配置参数 JSON
        Map<String, Object> configParams = new HashMap<>();
        configParams.put("itemId", dto.getItemId());
        configParams.put("quantity", dto.getQuantity());
        configParams.put("maxPrice", dto.getMaxPrice());
        configParams.put("buyerIds", dto.getBuyerIds());
        configParams.put("paymentId", dto.getPaymentId());
        configParams.put("retryCount", dto.getRetryCount());
        configParams.put("requestInterval", dto.getRequestInterval());

        if (dto.getConfigParams() != null) {
            try {
                Map<String, Object> extraParams = objectMapper.readValue(
                        dto.getConfigParams(), Map.class);
                configParams.putAll(extraParams);
            } catch (Exception e) {
                log.warn("Failed to parse configParams: {}", dto.getConfigParams());
            }
        }

        try {
            task.setConfigParams(objectMapper.writeValueAsString(configParams));
        } catch (Exception e) {
            throw new BizException(BizErrEnum.TASK_CONFIG_ERROR, "配置参数序列化失败");
        }

        task.setCreatorId(1L); // TODO: 从登录上下文获取
        grabTaskMapper.insert(task);

        log.info("Grab task created successfully, id={}", task.getId());
        return task.getId();
    }

    @Override
    public GrabTaskDetailDTO getTaskById(Long id) {
        log.info("Getting task by id: {}", id);

        GrabTask task = grabTaskMapper.selectById(id);
        if (task == null) {
            throw new BizException(BizErrEnum.TASK_NOT_FOUND);
        }

        return convertToDetailDTO(task);
    }

    @Override
    public List<GrabTaskDetailDTO> getAllTasks() {
        log.info("Getting all tasks");

        List<GrabTask> tasks = grabTaskMapper.selectList(null);
        return tasks.stream().map(this::convertToDetailDTO).collect(Collectors.toList());
    }

    @Override
    public Page<GrabTaskDetailDTO> getTasksByPage(int pageNum, int pageSize) {
        log.info("Getting tasks by page: pageNum={}, pageSize={}", pageNum, pageSize);

        Page<GrabTask> page = new Page<>(pageNum, pageSize);
        Page<GrabTask> taskPage = grabTaskMapper.selectPage(page,
                new LambdaQueryWrapper<GrabTask>().orderByDesc(GrabTask::getCreateTime));

        Page<GrabTaskDetailDTO> resultPage = new Page<>(pageNum, pageSize, taskPage.getTotal());
        List<GrabTaskDetailDTO> dtoList = taskPage.getRecords().stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);

        return resultPage;
    }

    @Override
    public void startTask(Long id) {
        log.info("Starting task: {}", id);

        GrabTask task = grabTaskMapper.selectById(id);
        if (task == null) {
            throw new BizException(BizErrEnum.TASK_NOT_FOUND);
        }

        if (task.getStatus() != GrabTaskStatusEnum.PENDING.getCode()
                && task.getStatus() != GrabTaskStatusEnum.PAUSED.getCode()) {
            throw new BizException(BizErrEnum.TASK_STATUS_INVALID);
        }

        task.setStatus(GrabTaskStatusEnum.RUNNING.getCode());
        grabTaskMapper.updateById(task);

        // 异步执行抢购任务
        executeTaskAsync(task);
    }

    @Override
    public void pauseTask(Long id) {
        log.info("Pausing task: {}", id);

        GrabTask task = grabTaskMapper.selectById(id);
        if (task == null) {
            throw new BizException(BizErrEnum.TASK_NOT_FOUND);
        }

        if (task.getStatus() != GrabTaskStatusEnum.RUNNING.getCode()) {
            throw new BizException(BizErrEnum.TASK_STATUS_INVALID);
        }

        task.setStatus(GrabTaskStatusEnum.PAUSED.getCode());
        grabTaskMapper.updateById(task);

        runningTasks.put(id, false);
    }

    @Override
    public void resumeTask(Long id) {
        log.info("Resuming task: {}", id);

        GrabTask task = grabTaskMapper.selectById(id);
        if (task == null) {
            throw new BizException(BizErrEnum.TASK_NOT_FOUND);
        }

        if (task.getStatus() != GrabTaskStatusEnum.PAUSED.getCode()) {
            throw new BizException(BizErrEnum.TASK_STATUS_INVALID);
        }

        task.setStatus(GrabTaskStatusEnum.RUNNING.getCode());
        grabTaskMapper.updateById(task);

        runningTasks.put(id, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long id) {
        log.info("Cancelling task: {}", id);

        GrabTask task = grabTaskMapper.selectById(id);
        if (task == null) {
            throw new BizException(BizErrEnum.TASK_NOT_FOUND);
        }

        task.setStatus(GrabTaskStatusEnum.CANCELLED.getCode());
        task.setResultMessage("任务已取消");
        grabTaskMapper.updateById(task);

        runningTasks.remove(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        log.info("Deleting task: {}", id);

        GrabTask task = grabTaskMapper.selectById(id);
        if (task == null) {
            throw new BizException(BizErrEnum.TASK_NOT_FOUND);
        }

        grabTaskMapper.deleteById(id);
    }

    @Override
    public String executeGrab(GrabTaskCreateDTO dto) {
        log.info("Executing immediate grab: {}", dto.getTaskName());

        // 根据任务类型选择策略
        String platform = dto.getTaskType();
        return grabStrategyManager.executeGrab(platform, dto);
    }

    /**
     * 异步执行抢购任务
     */
    private void executeTaskAsync(GrabTask task) {
        new Thread(() -> {
            log.info("Executing grab task async: {}", task.getTaskName());

            runningTasks.put(task.getId(), true);

            try {
                // 解析配置参数
                Map<String, Object> configParams = parseConfigParams(task.getConfigParams());
                String platform = task.getTaskType();

                // 等待到抢购时间
                waitForGrabTime(task.getGrabTime());

                // 检查任务是否被取消
                if (!runningTasks.getOrDefault(task.getId(), false)) {
                    return;
                }

                // 获取对应平台的策略
                GrabStrategy strategy = grabStrategyManager.getStrategy(platform);

                // 访问页面
                strategy.visitPage(task.getTargetUrl());

                // 循环尝试抢购
                int retryCount = (Integer) configParams.getOrDefault("retryCount", 3);
                int requestInterval = (Integer) configParams.getOrDefault("requestInterval", 500);

                for (int i = 0; i < retryCount; i++) {
                    if (!runningTasks.getOrDefault(task.getId(), false)) {
                        break;
                    }

                    if (strategy.checkStock()) {
                        @SuppressWarnings("unchecked")
                        List<Long> buyerIds = (List<Long>) configParams.get("buyerIds");
                        Integer quantity = (Integer) configParams.get("quantity");

                        if (strategy.submitOrder(quantity != null ? quantity : 1,
                                buyerIds != null ? buyerIds : new ArrayList<>())) {
                            updateTaskResult(task.getId(), "抢购成功，订单已提交");
                            strategy.close();
                            return;
                        }
                    }

                    // 等待间隔后重试
                    if (i < retryCount - 1) {
                        Thread.sleep(requestInterval);
                    }
                }

                updateTaskResult(task.getId(), "抢购失败，已达到最大重试次数");

            } catch (Exception e) {
                log.error("Grab task execution failed: ", e);
                updateTaskResult(task.getId(), "抢购失败：" + e.getMessage());
            } finally {
                runningTasks.remove(task.getId());
            }
        }).start();
    }

    /**
     * 等待到抢购时间
     */
    private void waitForGrabTime(LocalDateTime grabTime) throws InterruptedException {
        if (grabTime == null) {
            return;
        }

        long delay = java.time.Duration.between(LocalDateTime.now(), grabTime).toMillis();
        if (delay > 0) {
            log.info("Waiting for grab time: {} ms", delay);
            Thread.sleep(delay);
        }
    }

    /**
     * 解析配置参数
     */
    private Map<String, Object> parseConfigParams(String configJson) {
        try {
            return objectMapper.readValue(configJson, Map.class);
        } catch (Exception e) {
            log.error("Failed to parse config params: {}", configJson);
            return new HashMap<>();
        }
    }

    /**
     * 更新任务结果
     */
    private void updateTaskResult(Long taskId, String message) {
        GrabTask task = grabTaskMapper.selectById(taskId);
        if (task != null) {
            task.setStatus(GrabTaskStatusEnum.COMPLETED.getCode());
            task.setResultMessage(message);
            grabTaskMapper.updateById(task);
        }
    }

    /**
     * 转换为 DetailDTO
     */
    private GrabTaskDetailDTO convertToDetailDTO(GrabTask task) {
        GrabTaskDetailDTO dto = new GrabTaskDetailDTO();
        dto.setId(task.getId());
        dto.setTaskName(task.getTaskName());
        dto.setTaskType(task.getTaskType());
        dto.setTargetUrl(task.getTargetUrl());
        dto.setGrabTime(task.getGrabTime());
        dto.setStatus(task.getStatus());
        dto.setStatusDesc(getStatusDesc(task.getStatus()));
        dto.setResultMessage(task.getResultMessage());
        dto.setCreateTime(task.getCreateTime());
        dto.setUpdateTime(task.getUpdateTime());

        // 解析配置参数
        try {
            Map<String, Object> params = objectMapper.readValue(
                    task.getConfigParams(), Map.class);
            dto.setQuantity((Integer) params.get("quantity"));
            dto.setMaxPrice((Double) params.get("maxPrice"));

            @SuppressWarnings("unchecked")
            List<Long> buyerIds = (List<Long>) params.get("buyerIds");
            if (buyerIds != null) {
                List<GrabTaskDetailDTO.BuyerInfoDTO> buyerDTOs = new ArrayList<>();
                for (Long buyerId : buyerIds) {
                    GrabBuyer buyer = grabBuyerMapper.selectById(buyerId);
                    if (buyer != null) {
                        GrabTaskDetailDTO.BuyerInfoDTO buyerDTO = new GrabTaskDetailDTO.BuyerInfoDTO();
                        buyerDTO.setId(buyer.getId());
                        buyerDTO.setName(buyer.getName());
                        buyerDTO.setIdType(buyer.getIdType());
                        buyerDTO.setIdNumber(buyer.getIdNumber());
                        buyerDTO.setPhone(buyer.getPhone());
                        buyerDTOs.add(buyerDTO);
                    }
                }
                dto.setBuyers(buyerDTOs);
            }
        } catch (Exception e) {
            log.warn("Failed to parse config params for task {}", task.getId());
        }

        return dto;
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(Integer status) {
        for (GrabTaskStatusEnum s : GrabTaskStatusEnum.values()) {
            if (s.getCode() == status) {
                return s.getDescription();
            }
        }
        return "未知";
    }
}
