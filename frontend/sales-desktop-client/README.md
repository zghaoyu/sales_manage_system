# sales-desktop-client

Electron 桌面客户端壳，复用 `sales-admin-web` 作为主业务界面。

## 启动

```bash
npm install --workspaces=false
npm run dev
```

默认加载 `http://localhost:5175/`。如需指向其他管理端地址:

```bash
SALES_ADMIN_URL=http://localhost:5173/ npm run dev
```

当管理端地址不可访问时，客户端显示本地离线提示页。

## 校验

```bash
npm run build
```

当前 build 仅校验 Electron 主进程、preload 和离线页所需文件存在，并执行 Node 语法检查；安装包构建不在本 Story 范围内。
