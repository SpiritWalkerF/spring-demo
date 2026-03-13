package com.example.grabber.controller;

import com.example.grabber.common.result.ResultVO;
import com.example.grabber.entity.GrabBuyer;
import com.example.grabber.entity.GrabPayment;
import com.example.grabber.mapper.GrabBuyerMapper;
import com.example.grabber.mapper.GrabPaymentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购买人和支付账户管理控制器
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResourceManagerController {

    private final GrabBuyerMapper grabBuyerMapper;
    private final GrabPaymentMapper grabPaymentMapper;

    /* ==================== 购买人管理 ==================== */

    /**
     * 获取所有购买人
     */
    @GetMapping("/buyers")
    public ResultVO<List<GrabBuyer>> getAllBuyers() {
        List<GrabBuyer> buyers = grabBuyerMapper.selectList(null);
        return ResultVO.ok(buyers);
    }

    /**
     * 创建购买人
     */
    @PostMapping("/buyers")
    public ResultVO<Long> createBuyer(@Valid @RequestBody GrabBuyer buyer) {
        log.info("Creating buyer: {}", buyer.getName());
        buyer.setCreateTime(LocalDateTime.now());
        buyer.setUpdateTime(LocalDateTime.now());
        buyer.setDeleted(0);
        grabBuyerMapper.insert(buyer);
        return ResultVO.ok("购买人创建成功", buyer.getId());
    }

    /**
     * 更新购买人
     */
    @PutMapping("/buyers/{id}")
    public ResultVO<Void> updateBuyer(@PathVariable Long id, @RequestBody GrabBuyer buyer) {
        log.info("Updating buyer: {}", id);
        buyer.setId(id);
        buyer.setUpdateTime(LocalDateTime.now());
        grabBuyerMapper.updateById(buyer);
        return ResultVO.ok("购买人更新成功", null);
    }

    /**
     * 删除购买人
     */
    @DeleteMapping("/buyers/{id}")
    public ResultVO<Void> deleteBuyer(@PathVariable Long id) {
        log.info("Deleting buyer: {}", id);
        grabBuyerMapper.deleteById(id);
        return ResultVO.ok("购买人删除成功", null);
    }

    /* ==================== 支付账户管理 ==================== */

    /**
     * 获取所有支付账户
     */
    @GetMapping("/payments")
    public ResultVO<List<GrabPayment>> getAllPayments() {
        List<GrabPayment> payments = grabPaymentMapper.selectList(null);
        // 脱敏处理
        payments.forEach(p -> p.setAccount(maskAccount(p.getAccount())));
        payments.forEach(p -> p.setPassword("***"));
        return ResultVO.ok(payments);
    }

    /**
     * 创建支付账户
     */
    @PostMapping("/payments")
    public ResultVO<Long> createPayment(@Valid @RequestBody GrabPayment payment) {
        log.info("Creating payment account: {}", payment.getPaymentType());
        // TODO: 加密存储密码
        payment.setCreateTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        payment.setDeleted(0);
        grabPaymentMapper.insert(payment);
        return ResultVO.ok("支付账户创建成功", payment.getId());
    }

    /**
     * 更新支付账户
     */
    @PutMapping("/payments/{id}")
    public ResultVO<Void> updatePayment(@PathVariable Long id, @RequestBody GrabPayment payment) {
        log.info("Updating payment account: {}", id);
        payment.setId(id);
        payment.setUpdateTime(LocalDateTime.now());
        grabPaymentMapper.updateById(payment);
        return ResultVO.ok("支付账户更新成功", null);
    }

    /**
     * 删除支付账户
     */
    @DeleteMapping("/payments/{id}")
    public ResultVO<Void> deletePayment(@PathVariable Long id) {
        log.info("Deleting payment account: {}", id);
        grabPaymentMapper.deleteById(id);
        return ResultVO.ok("支付账户删除成功", null);
    }

    /**
     * 脱敏显示账号
     */
    private String maskAccount(String account) {
        if (account == null || account.length() < 6) {
            return "***";
        }
        return account.substring(0, 3) + "****" + account.substring(account.length() - 3);
    }
}
