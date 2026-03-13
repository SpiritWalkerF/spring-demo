package com.example.grabber.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 抢购任务详情 DTO
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
public class GrabTaskDetailDTO {

    /**
     * 任务 ID
     */
    private Long id;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务类型
     */
    private String taskType;

    /**
     * 目标 URL
     */
    private String targetUrl;

    /**
     * 抢购时间
     */
    private LocalDateTime grabTime;

    /**
     * 任务状态
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 执行结果信息
     */
    private String resultMessage;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 最大价格
     */
    private Double maxPrice;

    /**
     * 购买人列表
     */
    private List<BuyerInfoDTO> buyers;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 购买人信息 DTO
     */
    @Data
    public static class BuyerInfoDTO {
        private Long id;
        private String name;
        private String idType;
        private String idNumber;
        private String phone;
    }
}
