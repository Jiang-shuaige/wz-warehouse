# wz-web · 物资库存储管理系统前端

Vue 3 + Vite + Element Plus + ECharts 前端工程。

## 本地运行

```bash
npm install
npm run dev
```

默认使用内置 Mock 数据（见 `.env` 中 `VITE_USE_MOCK=true`），无需启动后端。

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 操作员 | `operator` | `oper123` |

## 连接真实后端

1. 将 `.env` 中的 `VITE_USE_MOCK` 改为 `false`；
2. 启动 `wz-server`（默认 `http://localhost:8081`）；
3. `npm run dev`，Vite 会自动把 `/api` 代理到后端。

## 构建

```bash
npm run build
npm run preview
```

项目使用相对资源路径（`base: './'`），可直接部署到 GitHub Pages 等静态托管。

完整项目说明、截图与后端启动方式见仓库根目录 [README](../README.md)。
