# sales-mobile

销售移动端，覆盖销售主任和办事处经理一期移动端页面。

技术栈：UniApp Vue2、uView、Vuex、Axios、ECharts。

## 当前骨架范围

- 销售主任：首页工作台、我的目标、工作计划、工作结果、个人中心。
- 办事处经理：首页驾驶舱、团队成员、待审核中心。
- API：统一通过 `utils/request.js` 访问 gateway，默认地址 `http://127.0.0.1:8080`。
- 登录态：`utils/token.js` 统一保存和清理 `accessToken`。

## 路由入口

- `/pages/sales-director/workbench/index`
- `/pages/sales-director/targets/index`
- `/pages/sales-director/plans/index`
- `/pages/sales-director/results/index`
- `/pages/sales-director/profile/index`
- `/pages/office-manager/workbench/index`
- `/pages/office-manager/team/index`
- `/pages/office-manager/approvals/index`

## 本地运行

```bash
npm --workspace sales-mobile run dev:h5
```

当前脚本依赖本机存在 `uni` CLI。若提示 `uni: command not found`，需要先安装或通过 HBuilderX/UniApp CLI 环境运行。
