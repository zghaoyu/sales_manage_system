package com.xianjin.spm.system.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.system.dto.SyncTaskResponse;
import com.xianjin.spm.system.dto.SystemOrgDeptResponse;
import com.xianjin.spm.system.dto.SystemOrgUserResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SystemOrgService {
    private final JdbcClient jdbcClient;
    private final RestClient restClient;
    private final String orgServiceBaseUrl;

    public SystemOrgService(
            JdbcClient jdbcClient,
            RestClient.Builder restClientBuilder,
            @Value("${system.org-service-base-url:${SALES_ORG_SERVICE_URL:http://127.0.0.1:8102}}") String orgServiceBaseUrl) {
        this.jdbcClient = jdbcClient;
        this.restClient = restClientBuilder.build();
        this.orgServiceBaseUrl = orgServiceBaseUrl;
    }

    public List<SystemOrgDeptResponse> orgTree() {
        List<DeptRow> rows = jdbcClient.sql("""
                        select id, dept_code, dept_name, parent_id, dept_type, leader_user_id,
                               sort_no, dept_status, source_type, feishu_dept_id, parent_feishu_dept_id,
                               sync_status, last_sync_time
                        from sys_dept
                        where is_deleted = 0
                        order by parent_id, sort_no, id
                        """)
                .query((rs, rowNum) -> new DeptRow(
                        rs.getLong("id"),
                        rs.getString("dept_code"),
                        rs.getString("dept_name"),
                        rs.getLong("parent_id"),
                        rs.getInt("dept_type"),
                        rs.getLong("leader_user_id"),
                        rs.getInt("sort_no"),
                        rs.getInt("dept_status"),
                        rs.getString("source_type"),
                        rs.getString("feishu_dept_id"),
                        rs.getString("parent_feishu_dept_id"),
                        rs.getString("sync_status"),
                        rs.getTimestamp("last_sync_time") == null ? null : rs.getTimestamp("last_sync_time").toLocalDateTime()))
                .list();
        return buildTree(rows);
    }

    public List<SystemOrgUserResponse> orgUsers(String keyword, Long deptId, Integer userStatus) {
        String like = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
        return jdbcClient.sql("""
                        select u.id, u.employee_no, u.username, u.mobile, u.email,
                               u.position_name, u.job_title,
                               u.dept_id, d.dept_name,
                               u.division_id, divi.dept_name as division_name,
                               u.office_id, office.dept_name as office_name,
                               u.manager_user_id, manager.username as manager_username,
                               u.user_status
                        from sys_user u
                        left join sys_dept d on d.id = u.dept_id and d.is_deleted = 0
                        left join sys_dept divi on divi.id = u.division_id and divi.is_deleted = 0
                        left join sys_dept office on office.id = u.office_id and office.is_deleted = 0
                        left join sys_user manager on manager.id = u.manager_user_id and manager.is_deleted = 0
                        where u.is_deleted = 0
                          and (:keyword is null or u.username like :keyword or u.employee_no like :keyword or u.mobile like :keyword)
                          and (:deptId is null or u.dept_id = :deptId or u.office_id = :deptId or u.division_id = :deptId)
                          and (:userStatus is null or u.user_status = :userStatus)
                        order by u.dept_id, u.id
                        limit 1000
                        """)
                .param("keyword", like)
                .param("deptId", deptId)
                .param("userStatus", userStatus)
                .query((rs, rowNum) -> {
                    Long userId = rs.getLong("id");
                    return new SystemOrgUserResponse(
                            userId,
                            rs.getString("employee_no"),
                            rs.getString("username"),
                            rs.getString("mobile"),
                            rs.getString("email"),
                            rs.getString("position_name"),
                            rs.getString("job_title"),
                            rs.getLong("dept_id"),
                            rs.getString("dept_name"),
                            rs.getLong("division_id"),
                            rs.getString("division_name"),
                            rs.getLong("office_id"),
                            rs.getString("office_name"),
                            rs.getLong("manager_user_id"),
                            rs.getString("manager_username"),
                            rs.getInt("user_status"),
                            findRoleCodes(userId));
                })
                .list();
    }

    public SyncTaskResponse startFeishuSync(Long operatorUserId) {
        String taskNo = "FEISHU-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        jdbcClient.sql("""
                        insert into sys_sync_task (
                            task_no, task_type, task_status, current_status, create_by, update_by, start_time
                        )
                        values (:taskNo, 'FEISHU_ORG', 'PENDING', '已创建任务，等待后台同步', :userId, :userId, current_timestamp)
                        """)
                .param("taskNo", taskNo)
                .param("userId", operatorUserId == null ? 0L : operatorUserId)
                .update();
        CompletableFuture.runAsync(() -> runFeishuSync(taskNo));
        return syncTask(taskNo);
    }

    public SyncTaskResponse syncTask(String taskNo) {
        if (taskNo == null || taskNo.isBlank()) {
            throw new BusinessException(400, "taskNo is required");
        }
        return jdbcClient.sql("""
                        select task_no, task_type, task_status, total_dept_count, synced_dept_count,
                               total_user_count, synced_user_count, failed_count, current_status, failure_reason,
                               start_time, end_time
                        from sys_sync_task
                        where task_no = :taskNo and is_deleted = 0
                        """)
                .param("taskNo", taskNo.trim())
                .query((rs, rowNum) -> new SyncTaskResponse(
                        rs.getString("task_no"),
                        rs.getString("task_type"),
                        rs.getString("task_status"),
                        rs.getInt("total_dept_count"),
                        rs.getInt("synced_dept_count"),
                        rs.getInt("total_user_count"),
                        rs.getInt("synced_user_count"),
                        rs.getInt("failed_count"),
                        rs.getString("current_status"),
                        rs.getString("failure_reason"),
                        rs.getTimestamp("start_time") == null ? null : rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getTimestamp("end_time") == null ? null : rs.getTimestamp("end_time").toLocalDateTime()))
                .optional()
                .orElseThrow(() -> new BusinessException(404, "sync task not found"));
    }

    private void runFeishuSync(String taskNo) {
        updateTask(taskNo, "RUNNING", "正在调用飞书通讯录同步", null, null, null, null, 0, null);
        try {
            Map<?, ?> response = restClient.post()
                    .uri(orgServiceBaseUrl + "/api/v1/org/feishu/sync-from-openapi")
                    .retrieve()
                    .body(Map.class);
            Object rawData = response == null ? null : response.get("data");
            Map<?, ?> data = rawData instanceof Map<?, ?> map ? map : Map.of();
            int departmentsFetched = intValue(data.get("departmentsFetched"));
            int usersFetched = intValue(data.get("usersFetched"));
            int deptSynced = intValue(data.get("deptCreated")) + intValue(data.get("deptUpdated"));
            int userSynced = intValue(data.get("userCreated")) + intValue(data.get("userUpdated"));
            int failedCount = intValue(data.get("skippedUsers"));
            updateTask(taskNo, "SUCCESS", "飞书组织同步完成", departmentsFetched, deptSynced, usersFetched, userSynced, failedCount, null);
            markSyncedRows();
        } catch (Exception ex) {
            updateTask(taskNo, "FAILED", "飞书组织同步失败", null, null, null, null, 1, ex.getMessage());
        }
    }

    private void updateTask(String taskNo, String status, String currentStatus,
                            Integer totalDept, Integer syncedDept, Integer totalUser, Integer syncedUser,
                            Integer failedCount, String failureReason) {
        jdbcClient.sql("""
                        update sys_sync_task
                        set task_status = :status,
                            current_status = :currentStatus,
                            total_dept_count = coalesce(:totalDept, total_dept_count),
                            synced_dept_count = coalesce(:syncedDept, synced_dept_count),
                            total_user_count = coalesce(:totalUser, total_user_count),
                            synced_user_count = coalesce(:syncedUser, synced_user_count),
                            failed_count = coalesce(:failedCount, failed_count),
                            failure_reason = coalesce(:failureReason, failure_reason),
                            end_time = case when :status in ('SUCCESS','FAILED') then current_timestamp else end_time end,
                            update_time = current_timestamp
                        where task_no = :taskNo
                        """)
                .param("taskNo", taskNo)
                .param("status", status)
                .param("currentStatus", currentStatus)
                .param("totalDept", totalDept)
                .param("syncedDept", syncedDept)
                .param("totalUser", totalUser)
                .param("syncedUser", syncedUser)
                .param("failedCount", failedCount)
                .param("failureReason", failureReason)
                .update();
    }

    private void markSyncedRows() {
        jdbcClient.sql("""
                        update sys_dept
                        set source_type = case when feishu_dept_id is null then source_type else 'FEISHU' end,
                            sync_status = case when dept_status = 1 then 'SYNCED' else 'DISABLED' end,
                            last_sync_time = current_timestamp
                        where is_deleted = 0
                        """)
                .update();
        jdbcClient.sql("""
                        insert into sys_user_dept (user_id, dept_id, is_primary, is_leader, position_name, role_tag, enabled)
                        select u.id, u.dept_id, 1, 0, u.position_name, r.role_code, 1
                        from sys_user u
                        left join sys_user_role ur on ur.user_id = u.id and ur.is_deleted = 0
                        left join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                        where u.is_deleted = 0 and u.dept_id > 0
                        on duplicate key update position_name = values(position_name),
                                                enabled = 1,
                                                is_deleted = 0,
                                                update_time = current_timestamp
                        """)
                .update();
    }

    private List<SystemOrgDeptResponse> buildTree(List<DeptRow> rows) {
        Map<Long, MutableDept> map = new LinkedHashMap<>();
        for (DeptRow row : rows) {
            map.put(row.id(), new MutableDept(row, new ArrayList<>()));
        }
        List<MutableDept> roots = new ArrayList<>();
        for (MutableDept node : map.values()) {
            MutableDept parent = map.get(node.row().parentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.children().add(node);
            }
        }
        return roots.stream().map(this::toResponse).toList();
    }

    private SystemOrgDeptResponse toResponse(MutableDept node) {
        DeptRow row = node.row();
        return new SystemOrgDeptResponse(
                row.id(), row.deptCode(), row.deptName(), row.parentId(), row.deptType(), row.leaderUserId(),
                row.sortNo(), row.deptStatus(), row.sourceType(), row.feishuDeptId(), row.parentFeishuDeptId(),
                row.syncStatus(), row.lastSyncTime(), node.children().size(),
                node.children().stream().map(this::toResponse).toList());
    }

    private List<String> findRoleCodes(Long userId) {
        return jdbcClient.sql("""
                        select r.role_code
                        from sys_user_role ur
                        join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                        where ur.user_id = :userId and ur.is_deleted = 0
                        order by r.id
                        """)
                .param("userId", userId)
                .query(String.class)
                .list();
    }

    private int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private record DeptRow(
            Long id,
            String deptCode,
            String deptName,
            Long parentId,
            Integer deptType,
            Long leaderUserId,
            Integer sortNo,
            Integer deptStatus,
            String sourceType,
            String feishuDeptId,
            String parentFeishuDeptId,
            String syncStatus,
            LocalDateTime lastSyncTime) {
    }

    private record MutableDept(DeptRow row, List<MutableDept> children) {
    }
}
