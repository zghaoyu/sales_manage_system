package com.xianjin.spm.workflow.repository;

import com.xianjin.spm.workflow.dto.ApprovalFlowConfigRequest;
import com.xianjin.spm.workflow.dto.ApprovalFlowConfigResponse;
import com.xianjin.spm.workflow.dto.ApprovalInstanceResponse;
import com.xianjin.spm.workflow.dto.ApprovalTaskResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * 通用审批流数据访问层。
 *
 * <p>WHY: 当前阶段先对接 PRD 已定义的 approval_* 业务表，保留 Flowable 依赖但不提前
 * 创建复杂 BPMN 模型，避免流程配置格式未确认前形成难以迁移的流程资产。</p>
 */
@Repository
public class ApprovalWorkflowRepository {
    private final JdbcClient jdbcClient;

    public ApprovalWorkflowRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * 查询审批流配置列表。
     *
     * @param bizType 业务类型
     * @param flowStatus 审批流状态
     * @return 审批流配置列表
     */
    public List<ApprovalFlowConfigResponse> findFlowConfigs(String bizType, Integer flowStatus) {
        StringBuilder sql = new StringBuilder("""
                select id, flow_code, flow_name, biz_type, scope_type, scope_id,
                       cast(node_config_json as char) as node_config_json,
                       flow_status, remark, update_time
                from approval_flow_config
                where is_deleted = 0
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        if (bizType != null && !bizType.isBlank()) {
            sql.append(" and biz_type = :bizType");
            params.put("bizType", bizType.trim());
        }
        if (flowStatus != null) {
            sql.append(" and flow_status = :flowStatus");
            params.put("flowStatus", flowStatus);
        }
        sql.append(" order by biz_type, scope_type, scope_id, id desc limit 200");

        JdbcClient.StatementSpec spec = jdbcClient.sql(sql.toString());
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            spec = spec.param(entry.getKey(), entry.getValue());
        }
        return spec.query(this::mapFlowConfig).list();
    }

    /**
     * 按流程编码查询启用的审批流配置。
     *
     * @param flowCode 审批流程编码
     * @return 审批流配置；不存在时为空
     */
    public Optional<ApprovalFlowConfigResponse> findEnabledFlowConfigByCode(String flowCode) {
        return jdbcClient.sql("""
                        select id, flow_code, flow_name, biz_type, scope_type, scope_id,
                               cast(node_config_json as char) as node_config_json,
                               flow_status, remark, update_time
                        from approval_flow_config
                        where flow_code = :flowCode and flow_status = 1 and is_deleted = 0
                        limit 1
                        """)
                .param("flowCode", flowCode)
                .query(this::mapFlowConfig)
                .optional();
    }

    /**
     * 按流程编码查询审批流配置。
     *
     * @param flowCode 审批流程编码
     * @return 审批流配置；不存在时为空
     */
    public Optional<ApprovalFlowConfigResponse> findFlowConfigByCode(String flowCode) {
        return jdbcClient.sql("""
                        select id, flow_code, flow_name, biz_type, scope_type, scope_id,
                               cast(node_config_json as char) as node_config_json,
                               flow_status, remark, update_time
                        from approval_flow_config
                        where flow_code = :flowCode and is_deleted = 0
                        limit 1
                        """)
                .param("flowCode", flowCode)
                .query(this::mapFlowConfig)
                .optional();
    }

    /**
     * 创建审批流配置。
     *
     * @param request 审批流配置请求
     * @param operatorUserId 操作人用户 ID
     * @return 影响行数
     */
    public int createFlowConfig(ApprovalFlowConfigRequest request, Long operatorUserId) {
        return jdbcClient.sql("""
                        insert into approval_flow_config
                        (flow_code, flow_name, biz_type, scope_type, scope_id, node_config_json,
                         flow_status, remark, create_by, update_by)
                        values
                        (:flowCode, :flowName, :bizType, :scopeType, :scopeId, :nodeConfigJson,
                         :flowStatus, :remark, :operatorUserId, :operatorUserId)
                        """)
                .param("flowCode", request.flowCode())
                .param("flowName", request.flowName())
                .param("bizType", request.bizType())
                .param("scopeType", request.scopeType())
                .param("scopeId", request.scopeId())
                .param("nodeConfigJson", normalizeJson(request.nodeConfigJson()))
                .param("flowStatus", request.flowStatus())
                .param("remark", request.remark())
                .param("operatorUserId", operatorUserId)
                .update();
    }

    /**
     * 修改审批流配置。
     *
     * @param request 审批流配置请求
     * @param operatorUserId 操作人用户 ID
     * @return 影响行数
     */
    public int updateFlowConfig(ApprovalFlowConfigRequest request, Long operatorUserId) {
        return jdbcClient.sql("""
                        update approval_flow_config
                        set flow_code = :flowCode,
                            flow_name = :flowName,
                            biz_type = :bizType,
                            scope_type = :scopeType,
                            scope_id = :scopeId,
                            node_config_json = :nodeConfigJson,
                            flow_status = :flowStatus,
                            remark = :remark,
                            update_by = :operatorUserId
                        where id = :id and is_deleted = 0
                        """)
                .param("id", request.id())
                .param("flowCode", request.flowCode())
                .param("flowName", request.flowName())
                .param("bizType", request.bizType())
                .param("scopeType", request.scopeType())
                .param("scopeId", request.scopeId())
                .param("nodeConfigJson", normalizeJson(request.nodeConfigJson()))
                .param("flowStatus", request.flowStatus())
                .param("remark", request.remark())
                .param("operatorUserId", operatorUserId)
                .update();
    }

    /**
     * 更新审批流配置状态。
     *
     * @param id 审批流配置 ID
     * @param flowStatus 状态：0 禁用，1 启用
     * @param operatorUserId 操作人用户 ID
     * @return 影响行数
     */
    public int updateFlowStatus(Long id, Integer flowStatus, Long operatorUserId) {
        return jdbcClient.sql("""
                        update approval_flow_config
                        set flow_status = :flowStatus, update_by = :operatorUserId
                        where id = :id and is_deleted = 0
                        """)
                .param("id", id)
                .param("flowStatus", flowStatus)
                .param("operatorUserId", operatorUserId)
                .update();
    }

    /**
     * 创建审批实例。
     *
     * @param instanceNo 审批实例编号
     * @param flowCode 审批流程编码
     * @param bizType 业务类型
     * @param bizId 业务 ID
     * @param title 审批标题
     * @param applyUserId 申请人用户 ID
     * @param remark 备注
     * @return 影响行数
     */
    public int createInstance(
            String instanceNo, String flowCode, String bizType, Long bizId,
            String title, Long applyUserId, String remark) {
        return jdbcClient.sql("""
                        insert into approval_instance
                        (instance_no, flow_code, biz_type, biz_id, title, apply_user_id,
                         current_node_no, approve_status, start_time, remark, create_by, update_by)
                        values
                        (:instanceNo, :flowCode, :bizType, :bizId, :title, :applyUserId,
                         1, 0, now(), :remark, :applyUserId, :applyUserId)
                        """)
                .param("instanceNo", instanceNo)
                .param("flowCode", flowCode)
                .param("bizType", bizType)
                .param("bizId", bizId)
                .param("title", title)
                .param("applyUserId", applyUserId)
                .param("remark", remark)
                .update();
    }

    /**
     * 按实例编号查询审批实例。
     *
     * @param instanceNo 审批实例编号
     * @return 审批实例；不存在时为空
     */
    public Optional<ApprovalInstanceResponse> findInstanceByNo(String instanceNo) {
        return jdbcClient.sql(instanceSql() + " where i.instance_no = :instanceNo and i.is_deleted = 0 limit 1")
                .param("instanceNo", instanceNo)
                .query(this::mapInstanceWithoutTasks)
                .optional();
    }

    /**
     * 按 ID 查询审批实例。
     *
     * @param instanceId 审批实例 ID
     * @return 审批实例；不存在时为空
     */
    public Optional<ApprovalInstanceResponse> findInstanceById(Long instanceId) {
        return jdbcClient.sql(instanceSql() + " where i.id = :instanceId and i.is_deleted = 0 limit 1")
                .param("instanceId", instanceId)
                .query(this::mapInstanceWithoutTasks)
                .optional();
    }

    /**
     * 创建 MVP 单节点审批任务。
     *
     * @param instanceId 审批实例 ID
     * @param approverUserId 审批人用户 ID
     * @param approverRoleCode 审批角色编码
     * @param applyUserId 申请人用户 ID
     * @return 影响行数
     */
    public int createFirstTask(Long instanceId, Long approverUserId, String approverRoleCode, Long applyUserId) {
        return jdbcClient.sql("""
                        insert into approval_task
                        (instance_id, node_no, node_name, approver_user_id, approver_role_code,
                         approve_status, sort_no, create_by, update_by)
                        values
                        (:instanceId, 1, 'MVP单节点审批', :approverUserId, :approverRoleCode,
                         0, 1, :applyUserId, :applyUserId)
                        """)
                .param("instanceId", instanceId)
                .param("approverUserId", approverUserId == null ? 0L : approverUserId)
                .param("approverRoleCode", approverRoleCode)
                .param("applyUserId", applyUserId)
                .update();
    }

    /**
     * 查询审批实例的任务列表。
     *
     * @param instanceId 审批实例 ID
     * @return 审批任务列表
     */
    public List<ApprovalTaskResponse> findTasksByInstanceId(Long instanceId) {
        return jdbcClient.sql(taskSql() + " where t.instance_id = :instanceId and t.is_deleted = 0 order by t.sort_no, t.id")
                .param("instanceId", instanceId)
                .query(this::mapTask)
                .list();
    }

    /**
     * 查询当前用户待办审批。
     *
     * @param userId 当前用户 ID
     * @param roleCodes 当前用户角色编码列表
     * @return 待办审批任务
     */
    public List<ApprovalTaskResponse> findPendingTasks(Long userId, List<String> roleCodes) {
        StringBuilder sql = new StringBuilder(taskSql())
                .append(" where t.is_deleted = 0 and t.approve_status = 0 and (t.approver_user_id = :userId");
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userId);
        appendRoleCondition(sql, params, roleCodes);
        sql.append(") order by t.create_time desc limit 200");
        return executeTaskQuery(sql.toString(), params);
    }

    /**
     * 查询当前用户已办审批。
     *
     * @param userId 当前用户 ID
     * @param roleCodes 当前用户角色编码列表
     * @return 已办审批任务
     */
    public List<ApprovalTaskResponse> findDoneTasks(Long userId, List<String> roleCodes) {
        StringBuilder sql = new StringBuilder(taskSql())
                .append(" where t.is_deleted = 0 and t.approve_status in (1, 2, 3, 4) and (t.approver_user_id = :userId");
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userId);
        appendRoleCondition(sql, params, roleCodes);
        sql.append(") order by t.approve_time desc, t.update_time desc limit 200");
        return executeTaskQuery(sql.toString(), params);
    }

    /**
     * 按 ID 查询审批任务。
     *
     * @param taskId 审批任务 ID
     * @return 审批任务；不存在时为空
     */
    public Optional<ApprovalTaskResponse> findTaskById(Long taskId) {
        return jdbcClient.sql(taskSql() + " where t.id = :taskId and t.is_deleted = 0 limit 1")
                .param("taskId", taskId)
                .query(this::mapTask)
                .optional();
    }

    /**
     * 查询审批实例的首个待处理任务。
     *
     * @param instanceId 审批实例 ID
     * @return 待处理任务；不存在时为空
     */
    public Optional<ApprovalTaskResponse> findFirstPendingTaskByInstanceId(Long instanceId) {
        return jdbcClient.sql(taskSql()
                        + " where t.instance_id = :instanceId and t.approve_status = 0 and t.is_deleted = 0"
                        + " order by t.sort_no, t.id limit 1")
                .param("instanceId", instanceId)
                .query(this::mapTask)
                .optional();
    }

    /**
     * 更新审批任务处理结果。
     *
     * @param taskId 审批任务 ID
     * @param approveStatus 审批状态：1 通过，2 驳回
     * @param approveComment 审批意见
     * @param operatorUserId 操作人用户 ID
     * @return 影响行数
     */
    public int handleTask(Long taskId, Integer approveStatus, String approveComment, Long operatorUserId) {
        return jdbcClient.sql("""
                        update approval_task
                        set approve_status = :approveStatus,
                            approve_comment = :approveComment,
                            approve_time = now(),
                            update_by = :operatorUserId
                        where id = :taskId and approve_status = 0 and is_deleted = 0
                        """)
                .param("taskId", taskId)
                .param("approveStatus", approveStatus)
                .param("approveComment", approveComment)
                .param("operatorUserId", operatorUserId)
                .update();
    }

    /**
     * 更新审批实例状态。
     *
     * @param instanceId 审批实例 ID
     * @param approveStatus 审批状态：1 通过，2 驳回
     * @param operatorUserId 操作人用户 ID
     * @return 影响行数
     */
    public int finishInstance(Long instanceId, Integer approveStatus, Long operatorUserId) {
        return jdbcClient.sql("""
                        update approval_instance
                        set approve_status = :approveStatus,
                            end_time = now(),
                            update_by = :operatorUserId
                        where id = :instanceId and approve_status = 0 and is_deleted = 0
                        """)
                .param("instanceId", instanceId)
                .param("approveStatus", approveStatus)
                .param("operatorUserId", operatorUserId)
                .update();
    }

    private List<ApprovalTaskResponse> executeTaskQuery(String sql, Map<String, Object> params) {
        JdbcClient.StatementSpec spec = jdbcClient.sql(sql);
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            spec = spec.param(entry.getKey(), entry.getValue());
        }
        return spec.query(this::mapTask).list();
    }

    private void appendRoleCondition(StringBuilder sql, Map<String, Object> params, List<String> roleCodes) {
        for (int index = 0; index < roleCodes.size(); index++) {
            String paramName = "roleCode" + index;
            sql.append(" or t.approver_role_code = :").append(paramName);
            params.put(paramName, roleCodes.get(index));
        }
    }

    private String normalizeJson(String nodeConfigJson) {
        if (nodeConfigJson == null || nodeConfigJson.isBlank()) {
            return "[]";
        }
        return nodeConfigJson;
    }

    private String instanceSql() {
        return """
                select i.id, i.instance_no, i.flow_code, i.biz_type, i.biz_id, i.title,
                       i.apply_user_id, i.current_node_no, i.approve_status, i.start_time,
                       i.end_time, i.remark
                from approval_instance i
                """;
    }

    private String taskSql() {
        return """
                select t.id, t.instance_id, i.instance_no, i.title, i.biz_type, i.biz_id,
                       t.node_no, t.node_name, t.approver_user_id, t.approver_role_code,
                       t.approve_status, t.approve_comment, t.approve_time, t.create_time
                from approval_task t
                join approval_instance i on i.id = t.instance_id and i.is_deleted = 0
                """;
    }

    private ApprovalFlowConfigResponse mapFlowConfig(ResultSet rs, int rowNum) throws SQLException {
        return new ApprovalFlowConfigResponse(
                rs.getLong("id"),
                rs.getString("flow_code"),
                rs.getString("flow_name"),
                rs.getString("biz_type"),
                rs.getInt("scope_type"),
                rs.getLong("scope_id"),
                rs.getString("node_config_json"),
                rs.getInt("flow_status"),
                rs.getString("remark"),
                rs.getObject("update_time", LocalDateTime.class)
        );
    }

    private ApprovalInstanceResponse mapInstanceWithoutTasks(ResultSet rs, int rowNum) throws SQLException {
        return new ApprovalInstanceResponse(
                rs.getLong("id"),
                rs.getString("instance_no"),
                rs.getString("flow_code"),
                rs.getString("biz_type"),
                rs.getLong("biz_id"),
                rs.getString("title"),
                rs.getLong("apply_user_id"),
                rs.getInt("current_node_no"),
                rs.getInt("approve_status"),
                rs.getObject("start_time", LocalDateTime.class),
                rs.getObject("end_time", LocalDateTime.class),
                rs.getString("remark"),
                List.of()
        );
    }

    private ApprovalTaskResponse mapTask(ResultSet rs, int rowNum) throws SQLException {
        return new ApprovalTaskResponse(
                rs.getLong("id"),
                rs.getLong("instance_id"),
                rs.getString("instance_no"),
                rs.getString("title"),
                rs.getString("biz_type"),
                rs.getLong("biz_id"),
                rs.getInt("node_no"),
                rs.getString("node_name"),
                rs.getLong("approver_user_id"),
                rs.getString("approver_role_code"),
                rs.getInt("approve_status"),
                rs.getString("approve_comment"),
                rs.getObject("approve_time", LocalDateTime.class),
                rs.getObject("create_time", LocalDateTime.class)
        );
    }
}
