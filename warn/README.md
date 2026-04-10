# 预警管理前端

这是一个内网单用户场景下的最小实现前端，包含：

- 仪表盘首页（支持周切换）
- 数据编辑页（预警记录 CRUD）
- 通过 `/api` 代理访问 Java 后端

## 本地启动

1. 安装依赖

```bash
npm install
```

2. 启动前端

```bash
npm run dev
```

前端默认地址：`http://localhost:5173`

## 后端要求

- 后端目录在同级：`../warn-backend`
- 后端默认地址：`http://localhost:8080`
- 前端通过 `vite.config.js` 中的 `/api` 代理访问后端

## 一键启动（工作区根目录）

在 `d:/Desktop/Project/warn` 下执行：

```powershell
./start-dev.ps1
```

说明：

- 已安装 Maven 时，会同时启动后端和前端
- 未安装 Maven 时，会提示并仅启动前端
