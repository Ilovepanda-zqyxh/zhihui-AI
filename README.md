# 智慧答题 - AI 答题应用平台

> 作者：xuh
>
> GitHub: https://github.com/

## 一、项目介绍

智慧答题是一款基于 Vue 3 + Spring Boot + Redis + ChatGLM + RxJava + SSE 的 **AI 答题应用平台。**

用户可以基于 AI 快速制作并发布答题应用，支持检索、分享、在线答题并基于 AI 得到回答总结；管理员可以集中管理和审核应用。

### 核心功能

- 用户可以创建、发布、分享答题应用
- 支持 AI 智能生成题目和分析答案
- 支持多种评分策略（自定义评分、AI 评分）
- 管理员可以审核和管理应用
- 支持暗黑模式切换
- 消息通知系统
- 批量操作功能

## 二、技术选型

### 前端

- Vue 3 + TypeScript
- Pinia 状态管理
- Vue Router 路由
- Arco Design 组件库
- Axios 请求库
- ECharts 图表库
- QRCode 二维码生成

### 后端

- Java Spring Boot
- MySQL 数据库
- Redis 缓存
- MyBatis-Plus
- Redisson 分布式锁
- Caffeine 本地缓存
- ChatGLM 大模型 AI 能力
- RxJava 响应式框架
- Shardingsphere 分库分表
- SSE 服务端推送

## 三、项目功能

### 用户模块
- 注册、登录
- 个人信息管理
- 密码修改（二次验证）

### 应用模块
- 创建应用
- 修改应用
- 审核发布和下架应用（管理员）
- 应用分享（二维码）

### 题目模块
- 创建题目
- 修改题目
- 删除题目
- AI 生成题目

### 评分模块
- 多种评分策略
- 创建评分结果
- 题目得分设置

### 回答模块
- 提交选择
- 回答记录
- AI 分析总结回答

### 统计分析模块
- 应用评分结果分析

### 系统功能
- 消息通知系统
- 暗黑模式切换
- 批量审核和删除

## 四、项目结构

```
yudada
├── yudada-backend          # 后端项目
│   ├── src/main/java
│   │   └── com/yupi/yudada
│   │       ├── controller  # 控制器
│   │       ├── service     # 服务层
│   │       ├── model       # 实体类
│   │       ├── config      # 配置类
│   │       └── utils       # 工具类
│   └── src/main/resources
│       ├── application.yml # 配置文件
│       └── mapper          # MyBatis 映射文件
│
└── yudada-frontend         # 前端项目
    ├── src
    │   ├── views           # 页面组件
    │   ├── components      # 公共组件
    │   ├── api             # API 接口
    │   ├── store           # 状态管理
    │   ├── router          # 路由配置
    │   └── styles          # 样式文件
    └── package.json
```

## 五、快速开始

### 后端启动

1. 安装 MySQL、Redis
2. 创建数据库，执行 `sql/` 目录下的 SQL 文件
3. 修改 `application.yml` 中的数据库和 Redis 配置
4. 配置 AI 模型 API Key
5. 运行 `MainApplication.java`

### 前端启动

```bash
cd yudada-frontend
npm install
npm run serve
```

## 六、项目亮点

1. **AI 能力集成**：基于 ChatGLM 大模型实现智能生成题目和分析答案
2. **多种评分策略**：支持自定义评分和 AI 智能评分
3. **响应式编程**：使用 RxJava 提升服务性能
4. **分库分表**：使用 Shardingsphere 优化系统
5. **完善的缓存方案**：Redis + Caffeine 多级缓存
6. **安全性**：API Key 加密存储、敏感操作二次验证
7. **用户体验**：暗黑模式、消息通知、平滑过渡动画

## 七、License

MIT License
