package com.example.grabber.service;

import com.example.grabber.dto.GrabTaskCreateDTO;
import com.example.grabber.service.impl.JdGrabStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * 抢购策略管理器
 * 根据平台类型选择合适的抢购策略
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GrabStrategyManager {

    private final JdGrabStrategy jdGrabStrategy;
    private final GrabStrategy[] allStrategies;

    /**
     * 根据平台获取抢购策略
     *
     * @param platform 平台标识
     * @return 抢购策略
     */
    public GrabStrategy getStrategy(String platform) {
        if (platform == null) {
            log.warn("Platform is null, using general strategy");
            return jdGrabStrategy; // 默认使用京东策略
        }

        for (GrabStrategy strategy : allStrategies) {
            if (strategy.supports(platform)) {
                log.info("Found strategy for platform: {} -> {}", platform, strategy.getClass().getSimpleName());
                return strategy;
            }
        }

        log.warn("No strategy found for platform: {}, using JD strategy as default", platform);
        return jdGrabStrategy;
    }

    /**
     * 执行抢购
     *
     * @param platform 平台
     * @param dto 任务配置
     * @return 执行结果
     */
    public String executeGrab(String platform, GrabTaskCreateDTO dto) {
        GrabStrategy strategy = getStrategy(platform);
        log.info("Executing grab using strategy: {}", strategy.getClass().getSimpleName());

        StringBuilder result = new StringBuilder();
        result.append("抢购执行结果 (").append(platform).append("):\n");

        try {
            // 1. 访问页面
            result.append("1. 访问商品页面...\n");
            if (!strategy.visitPage(dto.getTargetUrl())) {
                return result.append("   失败：无法访问页面").toString();
            }
            result.append("   成功\n");

            // 2. 检查库存
            result.append("2. 检查库存状态...\n");
            if (!strategy.checkStock()) {
                return result.append("   失败：无库存").toString();
            }
            result.append("   有货\n");

            // 3. 提交订单
            result.append("3. 提交订单...\n");
            if (!strategy.submitOrder(dto.getQuantity(), dto.getBuyerIds())) {
                return result.append("   失败：订单提交失败").toString();
            }
            result.append("   订单已提交\n");

            // 4. 支付（如果配置了）
            if (dto.getPaymentId() != null) {
                result.append("4. 执行支付...\n");
                // TODO: 获取支付账户信息并执行支付
                result.append("   支付功能待实现\n");
            }

            result.append("\n✅ 抢购完成！");

        } catch (Exception e) {
            log.error("Grab execution failed: ", e);
            result.append("\n❌ 抢购失败：").append(e.getMessage());
        } finally {
            strategy.close();
        }

        return result.toString();
    }

    /**
     * 异步执行抢购
     *
     * @param platform 平台
     * @param dto 任务配置
     * @return CompletableFuture
     */
    public CompletableFuture<String> executeGrabAsync(String platform, GrabTaskCreateDTO dto) {
        return CompletableFuture.supplyAsync(() -> executeGrab(platform, dto));
    }
}
