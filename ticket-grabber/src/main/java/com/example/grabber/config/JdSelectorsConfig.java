package com.example.grabber.config;

import lombok.Data;
import org.openqa.selenium.By;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * 京东页面元素定位器配置
 *
 * 注意：京东页面结构可能会变化，如果抢购失败，请检查并更新以下定位器
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "grabber.jd.selectors")
public class JdSelectorsConfig {

    /**
     * 登录相关元素
     */
    private LoginSelectors login = new LoginSelectors();

    /**
     * 商品详情相关元素
     */
    private ProductSelectors product = new ProductSelectors();

    /**
     * 购物车相关元素
     */
    private CartSelectors cart = new CartSelectors();

    /**
     * 结算相关元素
     */
    private CheckoutSelectors checkout = new CheckoutSelectors();

    /**
     * 登录选择器配置
     */
    @Data
    public static class LoginSelectors {
        /**
         * 账号登录标签
         */
        private String accountTab = ".login-box-tab-item[data-box='account']";

        /**
         * 用户名输入框
         */
        private String usernameInput = "#loginname";

        /**
         * 密码输入框
         */
        private String passwordInput = "#nloginpwd";

        /**
         * 登录按钮
         */
        private String loginButton = "#loginsubmit";

        /**
         * 清除按钮
         */
        private String clearButton = "#clear";

        /**
         * 用户昵称（登录成功后显示）
         */
        private String nickname = ".user-info .nickname";
    }

    /**
     * 商品选择器配置
     */
    @Data
    public static class ProductSelectors {
        /**
         * 库存状态
         */
        private String stockState = ".stock-state .stock-text";

        /**
         * 购买按钮
         */
        private String buyButton = "#InitCartUrl";

        /**
         * 加入购物车按钮
         */
        private String addToCartButton = ".btn-cart-lg, #choose-quantity .btn-cart";

        /**
         * 数量输入框
         */
        private String quantityInput = ".choose-quantity input.text, #choose-quantity .text";

        /**
         * 价格元素
         */
        private String price = ".price-entry .price";
    }

    /**
     * 购物车选择器配置
     */
    @Data
    public static class CartSelectors {
        /**
         * 商品复选框
         */
        private String checkbox = ".cart-item input[type='checkbox'].check-cart-item";

        /**
         * 去结算按钮
         */
        private String checkoutButton = ".cart-tools a.btn-checkout";

        /**
         * 全选复选框
         */
        private String selectAll = ".cart-header input[type='checkbox']";
    }

    /**
     * 结算选择器配置
     */
    @Data
    public static class CheckoutSelectors {
        /**
         * 服务条款复选框
         */
        private String agreementCheckbox = "input[id*='agreement']";

        /**
         * 提交订单按钮
         */
        private String submitOrderButton = ".submit-order-btn, .btn-submit-order";

        /**
         * 支付方式选项（支付宝）
         */
        private String alipayOption = ".payment-option[data-type='alipay']";

        /**
         * 支付方式选项（微信）
         */
        private String wechatOption = ".payment-option[data-type='wechat']";

        /**
         * 支付按钮
         */
        private String payButton = ".checkout-button, .pay-button";

        /**
         * 成功消息
         */
        private String successMessage = ".success-title, .order-success-message";
    }

    /**
     * 获取登录元素定位器 Map
     */
    public Map<String, By> getLoginSelectors() {
        Map<String, By> selectors = new HashMap<>();
        selectors.put("accountTab", By.cssSelector(login.getAccountTab()));
        selectors.put("usernameInput", By.cssSelector(login.getUsernameInput()));
        selectors.put("passwordInput", By.cssSelector(login.getPasswordInput()));
        selectors.put("loginButton", By.cssSelector(login.getLoginButton()));
        selectors.put("nickname", By.cssSelector(login.getNickname()));
        return selectors;
    }

    /**
     * 获取商品元素定位器 Map
     */
    public Map<String, By> getProductSelectors() {
        Map<String, By> selectors = new HashMap<>();
        selectors.put("stockState", By.cssSelector(product.getStockState()));
        selectors.put("buyButton", By.cssSelector(product.getBuyButton()));
        selectors.put("addToCartButton", By.cssSelector(product.getAddToCartButton()));
        selectors.put("quantityInput", By.cssSelector(product.getQuantityInput()));
        selectors.put("price", By.cssSelector(product.getPrice()));
        return selectors;
    }
}
