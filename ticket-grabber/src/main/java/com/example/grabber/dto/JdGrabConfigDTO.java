package com.example.grabber.dto;

import lombok.Data;

/**
 * 京东抢购配置 DTO
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
public class JdGrabConfigDTO {

    /**
     * 商品 SKU ID
     */
    private String skuId;

    /**
     * 商品 URL
     */
    private String itemUrl;

    /**
     * 购买数量
     */
    private Integer quantity = 1;

    /**
     * 最高限价（元）
     */
    private Double maxPrice;

    /**
     * 是否自动支付
     */
    private Boolean autoPay = false;

    /**
     * 支付方式：alipay, wechat, jdpay, bank
     */
    private String paymentType;

    /**
     * 收货地址 ID
     */
    private String addressId;

    /**
     * 发票类型：none, normal, electronic
     */
    private String invoiceType = "none";

    /**
     * 重试次数
     */
    private Integer retryCount = 5;

    /**
     * 重试间隔（毫秒）
     */
    private Integer retryInterval = 1000;

    /**
     * 是否提前加入购物车
     */
    private Boolean preAddToCart = true;

    /**
     * 抢购模式：cart(购物车模式), buyNow(立即购买模式)
     */
    private String grabMode = "cart";

    /**
     * 是否在抢购前刷新页面
     */
    private Boolean refreshBeforeGrab = true;

    /**
     * 页面刷新间隔（毫秒）
     */
    private Integer refreshInterval = 500;
}
