package com.example.grabber.service;

/**
 * 抢购策略接口
 * 不同平台的抢购逻辑实现此接口
 *
 * @author Developer
 * @date 2024-01-01
 */
public interface GrabStrategy {

    /**
     * 是否支持该平台
     *
     * @param platform 平台标识
     * @return 是否支持
     */
    boolean supports(String platform);

    /**
     * 登录平台
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录是否成功
     */
    boolean login(String username, String password);

    /**
     * 访问商品/票务页面
     *
     * @param url 目标 URL
     * @return 访问是否成功
     */
    boolean visitPage(String url);

    /**
     * 检查库存/余票
     *
     * @return 是否有库存
     */
    boolean checkStock();

    /**
     * 提交订单
     *
     * @param quantity 数量
     * @param buyerIds 购买人 ID 列表
     * @return 订单提交是否成功
     */
    boolean submitOrder(int quantity, java.util.List<Long> buyerIds);

    /**
     * 提交支付
     *
     * @param paymentAccount 支付账号
     * @param paymentPassword 支付密码
     * @return 支付是否成功
     */
    boolean submitPayment(String paymentAccount, String paymentPassword);

    /**
     * 关闭浏览器
     */
    void close();
}
