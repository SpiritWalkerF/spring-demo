package com.example.grabber.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 抢购任务创建 DTO
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
public class GrabTaskCreateDTO {

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    private String taskName;

    /**
     * 任务类型：concert, train, product
     */
    @NotBlank(message = "任务类型不能为空")
    private String taskType;

    /**
     * 目标 URL
     */
    @NotBlank(message = "目标 URL 不能为空")
    private String targetUrl;

    /**
     * 抢购时间
     */
    @NotNull(message = "抢购时间不能为空")
    private LocalDateTime grabTime;

    /**
     * 商品 ID/SKU
     */
    private String itemId;

    /**
     * 购买数量
     */
    @NotNull(message = "购买数量不能为空")
    private Integer quantity;

    /**
     * 最大价格（超过此价格不购买）
     */
    private Double maxPrice;

    /**
     * 购买人 ID 列表
     */
    private List<Long> buyerIds;

    /**
     * 支付账户 ID
     */
    private Long paymentId;

    /**
     * 重试次数
     */
    private Integer retryCount = 3;

    /**
     * 请求间隔（毫秒）
     */
    private Integer requestInterval = 500;

    /**
     * 额外配置参数（JSON 格式）
     */
    private String configParams;
}
