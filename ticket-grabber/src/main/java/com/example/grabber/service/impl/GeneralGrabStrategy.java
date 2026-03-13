package com.example.grabber.service.impl;

import com.example.grabber.service.GrabStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 通用抢购策略实现
 * 作为默认实现，具体平台需要自定义实现
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@Service
public class GeneralGrabStrategy extends BaseGrabStrategy {

    private static final String PLATFORM_NAME = "general";

    @Override
    public boolean supports(String platform) {
        return PLATFORM_NAME.equalsIgnoreCase(platform);
    }

    @Override
    protected String getPlatformName() {
        return PLATFORM_NAME;
    }

    @Override
    protected boolean doLogin(String username, String password) {
        log.info("General platform login - username: {}", username);
        // 通用实现：仅记录日志，不执行具体操作
        // 实际使用时需要根据具体平台实现登录逻辑
        waitForPageLoad();
        return true;
    }

    @Override
    protected boolean doCheckStock() {
        log.info("General platform check stock");
        // 通用实现：假设有库存
        // 实际使用时需要根据具体平台实现库存检查逻辑
        return true;
    }

    @Override
    protected boolean doSubmitOrder(int quantity, java.util.List<Long> buyerIds) {
        log.info("General platform submit order - quantity: {}, buyers: {}", quantity, buyerIds);
        // 通用实现：模拟订单提交
        // 实际使用时需要根据具体平台实现订单提交逻辑
        try {
            // 模拟处理时间
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    @Override
    protected boolean doSubmitPayment(String paymentAccount, String paymentPassword) {
        log.info("General platform submit payment - account: {}", maskAccount(paymentAccount));
        // 通用实现：模拟支付
        // 实际使用时需要根据具体平台实现支付逻辑
        try {
            // 模拟处理时间
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }
}
