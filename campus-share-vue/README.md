# 校园共享平台前端项目

## 项目介绍

校园共享平台是一个为大学生提供物品租借服务的平台，用户可以在平台上发布可租借的物品，或者租借其他用户发布的物品。

### 主要功能

- **物品浏览**：浏览平台上的所有可租借物品
- **物品搜索**：根据关键词搜索物品
- **物品筛选**：根据分类、校区、租借类型、价格等条件筛选物品
- **物品排序**：支持按发布时间、价格、浏览量等排序
- **物品详情**：查看物品的详细信息
- **订单管理**：创建、查看、管理订单
- **消息系统**：与其他用户进行聊天沟通
- **账户管理**：充值、提现、查看交易记录
- **用户管理**：个人信息管理、实名认证
- **管理员功能**：用户管理、物品审核、投诉处理、数据看板

## 技术栈

- **前端框架**：Vue 3 (Composition API)
- **状态管理**：Pinia
- **路由管理**：Vue Router
- **UI组件库**：Vant
- **网络请求**：Axios
- **构建工具**：Vite
- **开发语言**：TypeScript
- **测试框架**：Vitest

## 项目结构

```
├── public/           # 静态资源
├── src/
│   ├── api/          # API请求
│   ├── assets/       # 静态资源
│   ├── components/   # 组件
│   ├── router/       # 路由
│   ├── store/        # 状态管理
│   ├── utils/        # 工具函数
│   ├── views/        # 页面
│   ├── App.vue       # 根组件
│   ├── main.ts       # 入口文件
│   └── style.css     # 全局样式
├── tests/            # 测试文件
├── .env.development  # 开发环境配置
├── .env.production   # 生产环境配置
├── package.json      # 项目配置
├── tsconfig.json     # TypeScript配置
└── vite.config.ts    # Vite配置
```

## 安装和运行

### 环境要求

- Node.js 16+  
- npm 7+

### 安装依赖

```bash
npm install
```

### 运行开发服务器

```bash
npm run dev
```

### 构建生产版本

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

### 运行测试

```bash
npm run test
```

### 运行测试覆盖率

```bash
npm run test:coverage
```

## 环境配置

### 开发环境

在 `.env.development` 文件中配置：

```
VITE_API_BASE_URL=/api/v1
```

### 生产环境

在 `.env.production` 文件中配置：

```
VITE_API_BASE_URL=https://campus-share.com/api/v1
```

## 项目特点

1. **现代化技术栈**：使用Vue 3、TypeScript、Vite等现代前端技术
2. **响应式设计**：适配不同设备屏幕尺寸
3. **用户友好**：直观的界面设计，流畅的用户体验
4. **功能完整**：涵盖物品租借的完整流程
5. **代码质量**：良好的代码结构，类型安全
6. **可扩展性**：模块化设计，易于添加新功能

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 打开 Pull Request

## 许可证

MIT
