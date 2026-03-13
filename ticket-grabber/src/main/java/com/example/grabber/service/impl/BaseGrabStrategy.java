package com.example.grabber.service.impl;

import com.example.grabber.config.SeleniumProperties;
import com.example.grabber.service.GrabStrategy;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.util.List;

/**
 * 通用抢购策略抽象类
 * 提供基础的 Selenium 操作封装
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
public abstract class BaseGrabStrategy implements GrabStrategy {

    @Autowired
    protected WebDriver webDriver;

    @Autowired
    protected SeleniumProperties seleniumProperties;

    protected WebDriverWait wait;

    /**
     * 初始化等待对象
     */
    protected void initWait() {
        this.wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));
    }

    @Override
    public boolean login(String username, String password) {
        log.info("Executing login for platform: {}", getPlatformName());
        try {
            // 等待登录页面加载
            waitForPageLoad();

            // 由子类实现具体的登录逻辑
            return doLogin(username, password);
        } catch (Exception e) {
            log.error("Login failed: ", e);
            return false;
        }
    }

    @Override
    public boolean visitPage(String url) {
        log.info("Visiting page: {}", url);
        try {
            webDriver.get(url);
            waitForPageLoad();
            return true;
        } catch (Exception e) {
            log.error("Failed to visit page: ", e);
            return false;
        }
    }

    @Override
    public boolean checkStock() {
        log.info("Checking stock for platform: {}", getPlatformName());
        try {
            return doCheckStock();
        } catch (Exception e) {
            log.error("Failed to check stock: ", e);
            return false;
        }
    }

    @Override
    public boolean submitOrder(int quantity, List<Long> buyerIds) {
        log.info("Submitting order: quantity={}, buyers={}", quantity, buyerIds);
        try {
            return doSubmitOrder(quantity, buyerIds);
        } catch (Exception e) {
            log.error("Failed to submit order: ", e);
            return false;
        }
    }

    @Override
    public boolean submitPayment(String paymentAccount, String paymentPassword) {
        log.info("Submitting payment for account: {}", maskAccount(paymentAccount));
        try {
            return doSubmitPayment(paymentAccount, paymentPassword);
        } catch (Exception e) {
            log.error("Failed to submit payment: ", e);
            return false;
        }
    }

    @Override
    public void close() {
        log.info("Closing WebDriver");
        try {
            if (webDriver != null) {
                webDriver.quit();
            }
        } catch (Exception e) {
            log.error("Failed to close WebDriver: ", e);
        }
    }

    /**
     * 等待页面加载完成
     */
    protected void waitForPageLoad() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 等待元素出现
     */
    protected WebElement waitForElement(By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * 等待元素可点击
     */
    protected WebElement waitForElementClickable(By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(timeoutSeconds));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * 点击元素（使用 JavaScript）
     */
    protected void clickWithJS(WebElement element) {
        ((JavascriptExecutor) webDriver).executeScript("arguments[0].click();", element);
    }

    /**
     * 滚动到元素位置
     */
    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) webDriver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    /**
     * 脱敏显示账号
     */
    protected String maskAccount(String account) {
        if (account == null || account.length() < 4) {
            return "***";
        }
        return account.substring(0, 2) + "***" + account.substring(account.length() - 2);
    }

    /**
     * 获取平台名称
     *
     * @return 平台名称
     */
    protected abstract String getPlatformName();

    /**
     * 执行登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录是否成功
     */
    protected abstract boolean doLogin(String username, String password);

    /**
     * 检查库存
     *
     * @return 是否有库存
     */
    protected abstract boolean doCheckStock();

    /**
     * 提交订单
     *
     * @param quantity 数量
     * @param buyerIds 购买人 ID 列表
     * @return 订单提交是否成功
     */
    protected abstract boolean doSubmitOrder(int quantity, List<Long> buyerIds);

    /**
     * 提交支付
     *
     * @param paymentAccount 支付账号
     * @param paymentPassword 支付密码
     * @return 支付是否成功
     */
    protected abstract boolean doSubmitPayment(String paymentAccount, String paymentPassword);
}
