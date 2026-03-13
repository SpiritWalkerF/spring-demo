package com.example.grabber.service.impl;

import com.example.grabber.config.SeleniumProperties;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * 京东平台抢购策略实现
 *
 * 支持功能：
 * 1. 京东商品详情页访问
 * 2. 商品库存检查
 * 3. 加入购物车
 * 4. 快速结算
 * 5. 提交订单
 *
 * ⚠️ 注意：实际使用时需要根据京东页面结构调整元素定位器
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@Service
public class JdGrabStrategy extends BaseGrabStrategy {

    private static final String PLATFORM_NAME = "jd";

    /**
     * 京东登录页面 URL
     */
    private static final String JD_LOGIN_URL = "https://passport.jd.com/new/login.aspx";

    /**
     * 京东购物车 URL
     */
    private static final String JD_CART_URL = "https://cart.jd.com/cart.action";

    /**
     * 京东结算页面 URL
     */
    private static final String JD_CHECKOUT_URL = "https://trade.jd.com/shopping/order/getOrderInfo.action";

    @Autowired
    public JdGrabStrategy(WebDriver webDriver, SeleniumProperties seleniumProperties) {
        this.webDriver = webDriver;
        this.seleniumProperties = seleniumProperties;
        initWait();
    }

    @Override
    public boolean supports(String platform) {
        return PLATFORM_NAME.equalsIgnoreCase(platform) ||
               platform.toLowerCase().contains("jd") ||
               platform.toLowerCase().contains("京东");
    }

    @Override
    protected String getPlatformName() {
        return PLATFORM_NAME;
    }

    @Override
    protected boolean doLogin(String username, String password) {
        log.info("JD platform login start");
        try {
            // 1. 访问登录页面
            webDriver.get(JD_LOGIN_URL);
            waitForPageLoad();

            // 2. 切换到账号登录模式（如果默认是扫码登录）
            try {
                WebElement accountLoginTab = waitForElement(
                    By.cssSelector(".login-box-tab-item[data-box='account']"), 5);
                accountLoginTab.click();
                waitForPageLoad();
            } catch (Exception e) {
                log.debug("已是账号登录模式或元素未找到");
            }

            // 3. 输入用户名
            try {
                WebElement usernameInput = waitForElement(
                    By.id("loginname"), 10);
                usernameInput.clear();
                usernameInput.sendKeys(username);
                log.info("Username input completed");
            } catch (Exception e) {
                log.warn("Username input failed: {}", e.getMessage());
            }

            // 4. 输入密码
            try {
                WebElement passwordInput = waitForElement(
                    By.id("nloginpwd"), 10);
                passwordInput.clear();
                passwordInput.sendKeys(password);
                log.info("Password input completed");
            } catch (Exception e) {
                log.warn("Password input failed: {}", e.getMessage());
            }

            // 5. 清除可能的错误提示
            try {
                WebElement clearBtn = webDriver.findElement(By.id("clear"));
                if (clearBtn.isDisplayed()) {
                    clearBtn.click();
                }
            } catch (Exception e) {
                // 忽略
            }

            // 6. 点击登录按钮
            try {
                WebElement loginBtn = waitForElementClickable(
                    By.id("loginsubmit"), 10);
                clickWithJS(loginBtn);
                waitForPageLoad();
                log.info("Login button clicked");
            } catch (Exception e) {
                log.error("Login button click failed: {}", e.getMessage());
                return false;
            }

            // 7. 等待登录完成（检查是否跳转到首页或仍有登录页元素）
            Thread.sleep(3000);

            // 检查是否登录成功
            try {
                WebElement nickName = webDriver.findElement(By.cssSelector(".user-info .nickname"));
                if (nickName.isDisplayed()) {
                    log.info("JD login successful");
                    return true;
                }
            } catch (Exception e) {
                // 检查是否还在登录页面
                String currentUrl = webDriver.getCurrentUrl();
                if (currentUrl.contains("passport")) {
                    log.warn("Still on login page, login may have failed");
                    return false;
                }
            }

            log.info("JD login completed");
            return true;

        } catch (Exception e) {
            log.error("JD login failed: ", e);
            return false;
        }
    }

    @Override
    protected boolean doCheckStock() {
        log.info("JD checking stock");
        try {
            // 1. 检查是否有"有货"标识
            try {
                WebElement stockStatus = webDriver.findElement(
                    By.cssSelector(".stock-state .stock-text"));
                String stockText = stockStatus.getText();
                if (stockText.contains("有货") || stockText.contains("现货")) {
                    log.info("JD stock check: in stock - {}", stockText);
                    return true;
                }
                log.info("JD stock check: out of stock - {}", stockText);
                return false;
            } catch (Exception e) {
                // 如果没有找到库存状态，尝试其他方式
            }

            // 2. 检查购买按钮是否可用
            try {
                WebElement buyBtn = webDriver.findElement(By.id("InitCartUrl"));
                if (buyBtn.isEnabled() && buyBtn.isDisplayed()) {
                    String btnText = buyBtn.getText();
                    if (!btnText.contains("缺货") && !btnText.contains("无货")) {
                        log.info("JD stock check: buy button available");
                        return true;
                    }
                }
            } catch (Exception e) {
                // 继续尝试其他方式
            }

            // 3. 检查是否有"加入购物车"按钮
            try {
                WebElement addToCartBtn = waitForElement(
                    By.cssSelector("#choose-quantity .btn-cart, .btn-cart-lg"), 3);
                if (addToCartBtn.isEnabled()) {
                    log.info("JD stock check: add to cart button available");
                    return true;
                }
            } catch (Exception e) {
                // 无货
            }

            log.info("JD stock check: no stock available");
            return false;

        } catch (Exception e) {
            log.error("JD stock check failed: ", e);
            return false;
        }
    }

    @Override
    protected boolean doSubmitOrder(int quantity, List<Long> buyerIds) {
        log.info("JD submitting order: quantity={}, buyers={}", quantity, buyerIds);
        try {
            // 1. 点击"加入购物车"
            boolean addedToCart = addToCart(quantity);
            if (!addedToCart) {
                log.error("Failed to add item to cart");
                return false;
            }
            log.info("Item added to cart");

            // 2. 等待片刻后去结算
            Thread.sleep(1000);

            // 3. 跳转到购物车页面
            webDriver.get(JD_CART_URL);
            waitForPageLoad();
            Thread.sleep(2000);

            // 4. 勾选要购买的商品
            try {
                // 找到购物车中刚添加的商品复选框
                WebElement checkbox = waitForElement(
                    By.cssSelector(".cart-item input[type='checkbox'].check-cart-item"), 5);
                if (!checkbox.isSelected()) {
                    checkbox.click();
                    log.info("Item checkbox selected");
                }
            } catch (Exception e) {
                log.warn("Failed to select checkbox: {}", e.getMessage());
            }

            // 5. 点击"去结算"按钮
            try {
                WebElement checkoutBtn = waitForElementClickable(
                    By.cssSelector(".cart-tools a.btn-checkout"), 10);
                clickWithJS(checkoutBtn);
                log.info("Checkout button clicked");
                waitForPageLoad();
                Thread.sleep(3000);
            } catch (Exception e) {
                log.error("Checkout button click failed: {}", e.getMessage());
                return false;
            }

            // 6. 在结算页面，勾选服务条款（如果需要）
            try {
                WebElement agreementCheckbox = webDriver.findElement(
                    By.cssSelector("input[id*='agreement']"));
                if (!agreementCheckbox.isSelected()) {
                    agreementCheckbox.click();
                    log.info("Agreement checkbox checked");
                }
            } catch (Exception e) {
                log.debug("No agreement checkbox found or not required");
            }

            // 7. 点击"提交订单"按钮
            try {
                WebElement submitBtn = waitForElementClickable(
                    By.cssSelector(".submit-order-btn, .btn-submit-order"), 10);

                // 滚动到按钮位置
                scrollToElement(submitBtn);
                Thread.sleep(500);

                clickWithJS(submitBtn);
                log.info("Order submit button clicked");

                // 等待订单提交结果
                Thread.sleep(3000);

                // 检查是否提交成功
                String currentUrl = webDriver.getCurrentUrl();
                if (currentUrl.contains("success") || currentUrl.contains("thankyou")) {
                    log.info("JD order submitted successfully!");
                    return true;
                }

                // 检查页面上是否有成功提示
                try {
                    WebElement successMsg = webDriver.findElement(
                        By.cssSelector(".success-title, .order-success-message"));
                    if (successMsg.isDisplayed()) {
                        log.info("JD order submitted successfully (found success message)!");
                        return true;
                    }
                } catch (Exception e) {
                    // 没有成功消息
                }

                return true; // 默认认为成功，因为按钮已点击

            } catch (Exception e) {
                log.error("Order submit failed: {}", e.getMessage());
                return false;
            }

        } catch (Exception e) {
            log.error("JD submit order failed: ", e);
            return false;
        }
    }

    @Override
    protected boolean doSubmitPayment(String paymentAccount, String paymentPassword) {
        log.info("JD submitting payment: account={}", maskAccount(paymentAccount));
        try {
            // 1. 等待收银台页面加载
            waitForPageLoad();
            Thread.sleep(2000);

            // 2. 选择支付方式
            try {
                // 根据 paymentAccount 判断支付方式
                if (paymentAccount.contains("@") || paymentAccount.contains("alipay")) {
                    // 选择支付宝
                    WebElement alipayOption = waitForElement(
                        By.cssSelector(".payment-option[data-type='alipay']"), 5);
                    alipayOption.click();
                    log.info("Alipay payment method selected");
                } else if (paymentAccount.contains("wechat") || paymentAccount.contains("wx")) {
                    // 选择微信支付
                    WebElement wechatOption = waitForElement(
                        By.cssSelector(".payment-option[data-type='wechat']"), 5);
                    wechatOption.click();
                    log.info("WeChat payment method selected");
                } else {
                    // 默认选择白条或银行卡
                    WebElement defaultOption = waitForElement(
                        By.cssSelector(".payment-option:first-child"), 5);
                    defaultOption.click();
                    log.info("Default payment method selected");
                }
            } catch (Exception e) {
                log.warn("Failed to select payment method: {}", e.getMessage());
            }

            // 3. 点击"确认支付"按钮
            try {
                WebElement payBtn = waitForElementClickable(
                    By.cssSelector(".checkout-button, .pay-button"), 10);
                clickWithJS(payBtn);
                log.info("Payment button clicked");

                // 等待支付处理
                Thread.sleep(3000);

                return true;
            } catch (Exception e) {
                log.error("Payment button click failed: {}", e.getMessage());
                return false;
            }

        } catch (Exception e) {
            log.error("JD submit payment failed: ", e);
            return false;
        }
    }

    /**
     * 添加到购物车
     *
     * @param quantity 数量
     * @return 是否成功
     */
    private boolean addToCart(int quantity) {
        try {
            // 1. 设置购买数量
            try {
                WebElement quantityInput = waitForElement(
                    By.cssSelector(".choose-quantity input.text"), 5);
                quantityInput.clear();
                quantityInput.sendKeys(String.valueOf(quantity));
                log.info("Quantity set to: {}", quantity);
            } catch (Exception e) {
                log.warn("Failed to set quantity, using default");
            }

            // 2. 点击"加入购物车"按钮
            try {
                WebElement addToCartBtn = waitForElementClickable(
                    By.cssSelector("#choose-quantity .btn-cart, .btn-cart-lg, #InitCartUrl"), 10);
                clickWithJS(addToCartBtn);
                log.info("Add to cart button clicked");

                // 3. 等待购物车弹窗或确认
                Thread.sleep(2000);

                // 检查是否有成功提示
                try {
                    WebElement successMsg = webDriver.findElement(
                        By.cssSelector(".success-tips, .tip-success"));
                    if (successMsg.isDisplayed()) {
                        log.info("Add to cart successful");
                        return true;
                    }
                } catch (Exception e) {
                    // 没有成功消息，但可能已经添加
                }

                return true;

            } catch (Exception e) {
                log.error("Failed to click add to cart button: {}", e.getMessage());

                // 尝试备用方法：直接访问加购 URL
                String currentUrl = webDriver.getCurrentUrl();
                if (currentUrl.contains("item")) {
                    String skuId = extractSkuId(currentUrl);
                    if (skuId != null) {
                        String addToCartUrl = "https://cart.jd.com/gate.action?pid=" + skuId + "&pcount=" + quantity + "&ptype=1";
                        webDriver.get(addToCartUrl);
                        log.info("Direct add to cart URL accessed: {}", addToCartUrl);
                        return true;
                    }
                }

                return false;
            }

        } catch (Exception e) {
            log.error("Add to cart failed: ", e);
            return false;
        }
    }

    /**
     * 从商品 URL 提取 SKU ID
     *
     * @param url 商品 URL
     * @return SKU ID
     */
    private String extractSkuId(String url) {
        try {
            // 京东商品 URL 格式：https://item.jd.com/100012345678.html
            if (url.contains("item.jd.com/")) {
                String[] parts = url.split("/");
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].contains("jd.com") && i + 1 < parts.length) {
                        return parts[i + 1].replace(".html", "");
                    }
                }
            }
            // 尝试从参数中获取
            if (url.contains("?skuId=")) {
                return url.split("skuId=")[1].split("&")[0];
            }
        } catch (Exception e) {
            log.warn("Failed to extract SKU ID from URL: {}", url);
        }
        return null;
    }

    /**
     * 获取当前 URL（用于调试）
     */
    public String getCurrentUrl() {
        return webDriver.getCurrentUrl();
    }
}
