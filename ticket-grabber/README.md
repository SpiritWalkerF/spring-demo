# 🎫 抢购助手 (Ticket Grabber)

> ⚠️ **重要声明**: 本项目仅供学习浏览器自动化技术使用。请勿用于违反任何网站服务条款或法律法规的场景。使用者需自行承担法律责任。

## 项目简介

抢购助手是一个基于 Spring Boot + Selenium 的自动化抢购框架，支持：

- 🛒 **京东抢购**（完整实现）- 商品、茅台、手机等
- 🎤 演唱会门票抢购（大麦网等）
- 🚄 火车票抢购（12306）
- 🎬 电影票抢购
- 🔧 通用抢购任务

## ✅ 已实现功能

| 平台 | 状态 | 功能说明 |
|-----|------|---------|
| 京东 | ✅ 完成 | 登录、加购、结算、提交订单 |
| 通用 | ✅ 完成 | 基础抢购框架 |
| 天猫 | 🔄 待扩展 | 需实现特定平台逻辑 |
| 大麦 | 🔄 待扩展 | 需实现特定平台逻辑 |
| 12306 | 🔄 待扩展 | 需实现特定平台逻辑 |

## 技术栈

| 技术 | 版本 | 说明 |
|-----|------|-----|
| Spring Boot | 2.7.18 | 后端框架 |
| MyBatis Plus | 3.5.3.1 | ORM 框架 |
| Selenium | 4.15.0 | 浏览器自动化 |
| WebDriver Manager | 5.6.2 | 浏览器驱动管理 |
| H2 | - | 内存数据库 |
| Lombok | - | 代码简化 |

## 快速开始

### 1. 环境要求

- JDK 11+
- Maven 3.6+
- Chrome 浏览器（或其他支持的浏览器）

### 2. 克隆项目

```bash
cd ticket-grabber
```

### 3. 编译项目

```bash
mvn clean install
```

### 4. 运行项目

```bash
mvn spring-boot:run
```

### 5. 访问页面

打开浏览器访问：http://localhost:8081

## 项目结构

```
ticket-grabber/
├── src/main/java/com/example/grabber/
│   ├── TicketGrabberApplication.java    # 启动类
│   ├── config/                          # 配置类
│   │   ├── GlobalExceptionHandler.java  # 全局异常处理
│   │   ├── MybatisPlusConfig.java       # MyBatis 配置
│   │   ├── SeleniumProperties.java      # Selenium 配置
│   │   ├── ThreadPoolConfig.java        # 线程池配置
│   │   └── WebDriverConfig.java         # WebDriver 配置
│   ├── controller/                      # 控制器
│   │   ├── GrabTaskController.java      # 任务管理
│   │   └── ResourceManagerController.java # 资源管理
│   ├── dto/                             # 数据传输对象
│   │   ├── GrabTaskCreateDTO.java
│   │   └── GrabTaskDetailDTO.java
│   ├── entity/                          # 实体类
│   │   ├── GrabTask.java
│   │   ├── GrabBuyer.java
│   │   └── GrabPayment.java
│   ├── enums/                           # 枚举类
│   │   ├── BizErrEnum.java
│   │   ├── GrabTaskStatusEnum.java
│   │   └── GrabTaskTypeEnum.java
│   ├── mapper/                          # Mapper 接口
│   │   ├── GrabTaskMapper.java
│   │   ├── GrabBuyerMapper.java
│   │   └── GrabPaymentMapper.java
│   ├── service/                         # 服务层
│   │   ├── GrabStrategy.java            # 抢购策略接口
│   │   ├── GrabTaskService.java         # 任务服务
│   │   └── impl/
│   │       ├── BaseGrabStrategy.java    # 基础策略实现
│   │       ├── GeneralGrabStrategy.java # 通用策略
│   │       └── GrabTaskServiceImpl.java # 任务服务实现
│   └── common/                          # 公共模块
│       ├── exception/
│       │   └── BizException.java
│       └── result/
│           └── ResultVO.java
├── src/main/resources/
│   ├── application.yml                  # 配置文件
│   ├── schema.sql                       # 数据库脚本
│   └── static/                          # 静态资源
│       ├── index.html                   # 主页面
│       └── js/
│           └── app.js                   # 前端 JS
└── pom.xml                              # Maven 配置
```

## 核心功能

### 1. 抢购任务管理

- 创建定时抢购任务
- 立即执行抢购
- 任务状态管理（启动/暂停/恢复/取消）
- 任务列表查看

### 2. 购买人管理

- 添加/编辑/删除购买人
- 支持多种证件类型
- 证件号脱敏显示

### 3. 支付账户管理

- 支持支付宝/微信/银行卡
- 密码加密存储
- 账号脱敏显示

## 配置说明

### application.yml 主要配置

```yaml
# 服务端口
server:
  port: 8081

# Selenium 配置
selenium:
  browser: chrome          # 浏览器类型：chrome/firefox/edge
  headless: false          # 是否无头模式
  implicitly-wait: 10      # 隐式等待时间（秒）
  page-load-timeout: 30    # 页面加载超时（秒）

# 抢购配置
grabber:
  thread-pool:
    core-size: 5           # 核心线程数
    max-size: 20           # 最大线程数
  request-interval: 500    # 请求间隔（毫秒）
  max-retry: 3             # 最大重试次数
```

## 扩展开发

### 添加新的抢购策略

1. 继承 `BaseGrabStrategy` 类
2. 实现平台特定的方法

```java
@Service
public class ConcertGrabStrategy extends BaseGrabStrategy {

    @Override
    public boolean supports(String platform) {
        return "concert".equalsIgnoreCase(platform);
    }

    @Override
    protected boolean doLogin(String username, String password) {
        // 实现演唱会平台登录逻辑
        return true;
    }

    @Override
    protected boolean doCheckStock() {
        // 实现余票检查逻辑
        return true;
    }

    @Override
    protected boolean doSubmitOrder(int quantity, List<Long> buyerIds) {
        // 实现订单提交逻辑
        return true;
    }

    @Override
    protected boolean doSubmitPayment(String paymentAccount, String paymentPassword) {
        // 实现支付逻辑
        return true;
    }
}
```

## 注意事项

### ⚠️ 法律风险

1. **遵守服务条款**: 大多数票务和电商平台禁止自动化抢购
2. **个人信息保护**: 妥善保管身份证、支付账号等敏感信息
3. **合理使用**: 仅用于学习和研究目的

### ⚠️ 技术限制

1. **反爬虫机制**: 平台可能检测并封禁自动化脚本
2. **验证码**: 复杂验证码可能需要额外处理
3. **并发限制**: 高并发场景需要合理配置线程池

## 常见问题

### Q: 浏览器无法启动？

A: 确保已安装 Chrome 浏览器，WebDriver Manager 会自动下载对应驱动。

### Q: 抢购失败？

A: 检查以下项：
- 目标 URL 是否可访问
- 抢购时间是否已到达
- 网络是否正常
- 查看日志排查具体原因

### Q: 如何修改请求间隔？

A: 在创建任务时设置 `requestInterval` 参数，或在配置文件中修改默认值。

## 后续优化方向

- [ ] 支持更多平台（大麦、12306、京东等）
- [ ] 验证码识别集成
- [ ] 多账号轮询
- [ ] 智能重试策略
- [ ] 抢购成功率统计
- [ ] 微信/短信通知

## 许可证

本项目仅供学习交流使用，不得用于商业目的。

## 贡献指南

欢迎提交 Issue 和 Pull Request！

---

**最后提醒**: 请合法合规使用本工具，对自己的行为负责！
