# Spring Demo 项目

前后端分离的项目模板，后端使用 Spring Boot + MyBatis-Plus + SQLite，前端使用 React + TypeScript + Ant Design。

## 技术栈

### 后端
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3.1
- SQLite 3.42.0.0
- Lombok

### 前端
- React 18
- TypeScript 5
- Ant Design 5
- Axios

## 项目结构

```
spring-demo/
├── src/main/java/com/example/demo/
│   ├── DemoApplication.java          # 启动类
│   ├── common/
│   │   ├── constants/                # 常量类
│   │   │   └── CommonConstants.java
│   │   ├── enums/                    # 枚举类
│   │   │   └── BizErrEnum.java
│   │   ├── exception/                # 异常类
│   │   │   └── BizException.java
│   │   └── result/                   # 统一响应
│   │       └── ResultVO.java
│   ├── config/
│   │   ├── GlobalExceptionHandler.java  # 全局异常处理
│   │   └── MybatisPlusConfig.java    # MyBatis-Plus 配置
│   ├── controller/
│   │   ├── HealthController.java     # 健康检查接口
│   │   └── UserController.java       # 用户管理接口
│   ├── entity/
│   │   └── User.java                 # 用户实体 (PO)
│   ├── mapper/
│   │   └── UserMapper.java           # 用户数据访问层
│   ├── service/
│   │   ├── UserService.java          # 用户服务接口
│   │   └── UserServiceImpl.java      # 用户服务实现
│   ├── bo/                           # 业务对象
│   │   └── UserBO.java
│   └── vo/                           # 视图对象
│       ├── UserVO.java               # 请求视图
│       └── UserResultVO.java         # 响应视图
├── src/main/resources/
│   ├── application.yml               # 主配置文件
│   ├── application-dev.yml           # 开发环境配置
│   ├── application-prod.yml          # 生产环境配置
│   └── mybatis.yml                   # MyBatis 配置
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── api/                      # API 接口封装
│   │   │   └── user.ts
│   │   ├── types/                    # TypeScript 类型定义
│   │   │   └── index.ts
│   │   ├── utils/                    # 工具函数
│   │   │   └── request.ts
│   │   ├── App.tsx                   # 主应用
│   │   └── main.tsx                  # 入口文件
│   ├── package.json
│   ├── tsconfig.json
│   └── vite.config.ts
├── data/                             # SQLite 数据库文件
├── pom.xml
└── README.md
```

## API 接口

### 用户管理接口

| 方法   | 路径              | 描述         |
|--------|-------------------|--------------|
| GET    | /api/users        | 获取所有用户 |
| GET    | /api/users/page   | 分页查询用户 |
| GET    | /api/users/{id}   | 获取用户详情 |
| POST   | /api/users        | 创建用户     |
| PUT    | /api/users/{id}   | 更新用户     |
| DELETE | /api/users/{id}   | 删除用户     |

### 其他接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/ | 欢迎接口 |
| GET | /api/health | 健康检查 |

## 快速开始

### 前提条件
- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- npm 或 yarn

### 后端启动

```bash
cd d:\02.Code\909Code\spring-demo
mvn spring-boot:run
```

后端服务运行在：http://localhost:8888/api

### 前端启动

```bash
cd d:\02.Code\909Code\spring-demo\frontend
npm install
npm run dev
```

前端服务运行在：http://localhost:3000

## 测试示例

### 获取所有用户
```bash
curl http://localhost:8888/api/users
```

### 创建用户
```bash
curl -X POST http://localhost:8888/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@example.com","age":25}'
```

### 更新用户
```bash
curl -X PUT http://localhost:8888/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"email":"newemail@example.com","age":26}'
```

### 删除用户
```bash
curl -X DELETE http://localhost:8888/api/users/1
```

## 编码规范

- 遵循阿里巴巴 Java 编码规范
- 领域模型分层：VO、BO、PO、DTO
- 统一使用 ResultVO 封装响应结果
- 业务异常使用 BizErrEnum 枚举定义
- 前后端分离，通过 RESTful API 交互

## 注意事项

1. 数据库文件存储在 `data/spring-demo.db`，删除该文件将清空所有数据
2. 开发环境开启 SQL 日志打印，生产环境请关闭
3. 首次运行前请确保 `data` 目录存在
