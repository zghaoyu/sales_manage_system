# Backend

Spring Boot 3 + Spring Cloud Alibaba 多模块骨架。

## 模块

- `sales-common`：公共响应、常量、基础工具。
- `sales-gateway`：API网关。
- `sales-auth-service`：认证权限。
- `sales-org-service`：组织用户。
- `sales-target-service`：指标目标。
- `sales-process-service`：计划、结果、日报等工作过程。
- `sales-evaluation-service`：评价评分。
- `sales-dashboard-service`：看板、排行、快照。
- `sales-message-service`：飞书消息、系统消息。
- `sales-file-service`：附件、导入导出、文件生成。
- `sales-system-service`：字典、参数、任务、日志。
- `sales-ai-service`：AI配置、任务、Agent能力占位。
- `sales-workflow-service`：Flowable通用审批流。

## 构建

```bash
mvn clean package
```

当前只落地工程骨架，不包含业务接口实现。
