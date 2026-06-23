package com.xianjin.spm.system.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.system.dto.DataScopeConfigRequest;
import com.xianjin.spm.system.dto.DataScopeConfigResponse;
import com.xianjin.spm.system.dto.EffectiveDataScopeResponse;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DataScopeService {
    private static final Set<String> VALID_SCOPES = Set.of(
            "SELF",
            "SELF_AND_SUBORDINATE",
            "DEPT",
            "DEPT_AND_CHILDREN",
            "CUSTOM_DEPT",
            "CUSTOM_USER",
            "ALL");

    private final JdbcClient jdbcClient;

    public DataScopeService(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public EffectiveDataScopeResponse getUserEffectiveDataScope(Long userId) {
        Long uid = requireUserId(userId);
        UserBase user = findUser(uid);
        List<ScopeRule> rules = new ArrayList<>();
        rules.addAll(findRoleScopeRules(uid));
        rules.addAll(findUserScopeRules(uid));
        if (rules.isEmpty()) {
            rules.add(new ScopeRule(0L, uid, "SELF", 0L, false, 0L, true, null));
        }

        Set<String> scopeTypes = new LinkedHashSet<>();
        Set<Long> visibleDeptIds = new LinkedHashSet<>();
        Set<Long> visibleUserIds = new LinkedHashSet<>();
        visibleUserIds.add(uid);

        boolean allData = false;
        for (ScopeRule rule : rules) {
            String scope = normalizeScope(rule.scopeType());
            scopeTypes.add(scope);
            if ("ALL".equals(scope)) {
                allData = true;
                break;
            }
            applyRule(rule, user, visibleDeptIds, visibleUserIds);
        }

        if (allData) {
            visibleDeptIds = new LinkedHashSet<>(findAllDeptIds());
            visibleUserIds = new LinkedHashSet<>(findAllUserIds());
        } else if (!visibleDeptIds.isEmpty()) {
            visibleUserIds.addAll(findUsersInDeptIds(visibleDeptIds));
        }

        return new EffectiveDataScopeResponse(
                uid,
                allData,
                List.copyOf(scopeTypes),
                List.copyOf(visibleDeptIds),
                List.copyOf(visibleUserIds));
    }

    public List<Long> getVisibleDeptIds(Long userId) {
        return getUserEffectiveDataScope(userId).visibleDeptIds();
    }

    public List<Long> getVisibleUserIds(Long userId) {
        return getUserEffectiveDataScope(userId).visibleUserIds();
    }

    public boolean checkUserCanAccessTargetUser(Long currentUserId, Long targetUserId) {
        if (targetUserId == null || targetUserId <= 0) {
            return false;
        }
        EffectiveDataScopeResponse scope = getUserEffectiveDataScope(currentUserId);
        return Boolean.TRUE.equals(scope.allData()) || scope.visibleUserIds().contains(targetUserId);
    }

    public boolean checkUserCanAccessDept(Long currentUserId, Long deptId) {
        if (deptId == null || deptId <= 0) {
            return false;
        }
        EffectiveDataScopeResponse scope = getUserEffectiveDataScope(currentUserId);
        return Boolean.TRUE.equals(scope.allData()) || scope.visibleDeptIds().contains(deptId);
    }

    public List<DataScopeConfigResponse> roleDataScopes(Long roleId) {
        return jdbcClient.sql("""
                        select s.id, s.role_id, null as user_id, s.scope_type, s.dept_id, d.dept_name,
                               s.include_children, s.user_id as target_user_id, u.username as target_username,
                               s.enabled, null as remark
                        from sys_role_data_scope s
                        left join sys_dept d on d.id = s.dept_id and d.is_deleted = 0
                        left join sys_user u on u.id = s.user_id and u.is_deleted = 0
                        where s.role_id = :roleId and s.is_deleted = 0
                        order by s.id
                        """)
                .param("roleId", requireId(roleId, "roleId is required"))
                .query(this::toConfigResponse)
                .list();
    }

    public List<DataScopeConfigResponse> userDataScopes(Long userId) {
        return jdbcClient.sql("""
                        select s.id, null as role_id, s.user_id, s.scope_type, s.dept_id, d.dept_name,
                               s.include_children, s.target_user_id, u.username as target_username,
                               s.enabled, s.remark
                        from sys_user_data_scope s
                        left join sys_dept d on d.id = s.dept_id and d.is_deleted = 0
                        left join sys_user u on u.id = s.target_user_id and u.is_deleted = 0
                        where s.user_id = :userId and s.is_deleted = 0
                        order by s.id
                        """)
                .param("userId", requireUserId(userId))
                .query(this::toConfigResponse)
                .list();
    }

    @Transactional
    public Long createRoleDataScope(DataScopeConfigRequest request) {
        Long roleId = requireId(request.roleId(), "roleId is required");
        String scope = normalizeScope(request.scopeType());
        validateTarget(scope, request.deptId(), request.targetUserId());
        long deptId = defaultLong(request.deptId());
        long userId = defaultLong(request.targetUserId());
        jdbcClient.sql("""
                        insert into sys_role_data_scope (role_id, scope_type, dept_id, include_children, user_id, enabled)
                        values (:roleId, :scopeType, :deptId, :includeChildren, :userId, :enabled)
                        on duplicate key update include_children = values(include_children),
                                                enabled = values(enabled),
                                                is_deleted = 0,
                                                update_time = current_timestamp
                        """)
                .param("roleId", roleId)
                .param("scopeType", scope)
                .param("deptId", deptId)
                .param("includeChildren", boolInt(request.includeChildren()))
                .param("userId", userId)
                .param("enabled", boolInt(request.enabled(), true))
                .update();
        return jdbcClient.sql("""
                        select id
                        from sys_role_data_scope
                        where role_id = :roleId
                          and scope_type = :scopeType
                          and dept_id = :deptId
                          and user_id = :userId
                          and is_deleted = 0
                        """)
                .param("roleId", roleId)
                .param("scopeType", scope)
                .param("deptId", deptId)
                .param("userId", userId)
                .query(Long.class)
                .single();
    }

    @Transactional
    public boolean updateRoleDataScope(Long id, DataScopeConfigRequest request) {
        String scope = normalizeScope(request.scopeType());
        validateTarget(scope, request.deptId(), request.targetUserId());
        int updated = jdbcClient.sql("""
                        update sys_role_data_scope
                        set scope_type = :scopeType,
                            dept_id = :deptId,
                            include_children = :includeChildren,
                            user_id = :userId,
                            enabled = :enabled,
                            update_time = current_timestamp
                        where id = :id and is_deleted = 0
                        """)
                .param("id", requireId(id, "id is required"))
                .param("scopeType", scope)
                .param("deptId", defaultLong(request.deptId()))
                .param("includeChildren", boolInt(request.includeChildren()))
                .param("userId", defaultLong(request.targetUserId()))
                .param("enabled", boolInt(request.enabled(), true))
                .update();
        return updated > 0;
    }

    @Transactional
    public boolean deleteRoleDataScope(Long id) {
        return softDelete("sys_role_data_scope", id);
    }

    @Transactional
    public Long createUserDataScope(DataScopeConfigRequest request) {
        Long userId = requireUserId(request.userId());
        String scope = normalizeScope(request.scopeType());
        validateTarget(scope, request.deptId(), request.targetUserId());
        long deptId = defaultLong(request.deptId());
        long targetUserId = defaultLong(request.targetUserId());
        jdbcClient.sql("""
                        insert into sys_user_data_scope (
                            user_id, owner_user_id, scope_type, legacy_scope_type,
                            dept_id, include_children, target_user_id, legacy_user_id, enabled, remark
                        )
                        values (:userId, :userId, :scopeType, :legacyScopeType,
                                :deptId, :includeChildren, :targetUserId, :targetUserId, :enabled, :remark)
                        on duplicate key update include_children = values(include_children),
                                                enabled = values(enabled),
                                                remark = values(remark),
                                                is_deleted = 0,
                                                update_time = current_timestamp
                        """)
                .param("userId", userId)
                .param("scopeType", scope)
                .param("legacyScopeType", legacyScopeType(scope))
                .param("deptId", deptId)
                .param("includeChildren", boolInt(request.includeChildren()))
                .param("targetUserId", targetUserId)
                .param("enabled", boolInt(request.enabled(), true))
                .param("remark", request.remark())
                .update();
        return jdbcClient.sql("""
                        select id
                        from sys_user_data_scope
                        where user_id = :userId
                          and scope_type = :scopeType
                          and dept_id = :deptId
                          and target_user_id = :targetUserId
                          and is_deleted = 0
                        """)
                .param("userId", userId)
                .param("scopeType", scope)
                .param("deptId", deptId)
                .param("targetUserId", targetUserId)
                .query(Long.class)
                .single();
    }

    @Transactional
    public boolean updateUserDataScope(Long id, DataScopeConfigRequest request) {
        String scope = normalizeScope(request.scopeType());
        validateTarget(scope, request.deptId(), request.targetUserId());
        int updated = jdbcClient.sql("""
                        update sys_user_data_scope
                        set scope_type = :scopeType,
                            legacy_scope_type = :legacyScopeType,
                            dept_id = :deptId,
                            include_children = :includeChildren,
                            target_user_id = :targetUserId,
                            legacy_user_id = :targetUserId,
                            enabled = :enabled,
                            remark = :remark,
                            update_time = current_timestamp
                        where id = :id and is_deleted = 0
                        """)
                .param("id", requireId(id, "id is required"))
                .param("scopeType", scope)
                .param("legacyScopeType", legacyScopeType(scope))
                .param("deptId", defaultLong(request.deptId()))
                .param("includeChildren", boolInt(request.includeChildren()))
                .param("targetUserId", defaultLong(request.targetUserId()))
                .param("enabled", boolInt(request.enabled(), true))
                .param("remark", request.remark())
                .update();
        return updated > 0;
    }

    @Transactional
    public boolean deleteUserDataScope(Long id) {
        return softDelete("sys_user_data_scope", id);
    }

    private void applyRule(ScopeRule rule, UserBase user, Set<Long> deptIds, Set<Long> userIds) {
        String scope = normalizeScope(rule.scopeType());
        switch (scope) {
            case "SELF" -> userIds.add(user.id());
            case "SELF_AND_SUBORDINATE" -> {
                userIds.add(user.id());
                userIds.addAll(findSubordinateUserIds(user.id()));
            }
            case "DEPT" -> addPositive(deptIds, effectiveDeptId(rule, user));
            case "DEPT_AND_CHILDREN" -> addDeptAndChildren(deptIds, effectiveDeptId(rule, user));
            case "CUSTOM_DEPT" -> {
                if (Boolean.TRUE.equals(rule.includeChildren())) {
                    addDeptAndChildren(deptIds, rule.deptId());
                } else {
                    addPositive(deptIds, rule.deptId());
                }
            }
            case "CUSTOM_USER" -> addPositive(userIds, rule.targetUserId());
            default -> {
            }
        }
    }

    private Long effectiveDeptId(ScopeRule rule, UserBase user) {
        if (rule.deptId() != null && rule.deptId() > 0) {
            return rule.deptId();
        }
        return user.deptId();
    }

    private void addDeptAndChildren(Set<Long> values, Long deptId) {
        if (deptId == null || deptId <= 0) {
            return;
        }
        values.add(deptId);
        ArrayDeque<Long> pending = new ArrayDeque<>();
        pending.add(deptId);
        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();
            List<Long> children = jdbcClient.sql("""
                            select id from sys_dept
                            where parent_id = :parentId
                              and is_deleted = 0
                              and dept_status = 1
                            """)
                    .param("parentId", current)
                    .query(Long.class)
                    .list();
            for (Long child : children) {
                if (values.add(child)) {
                    pending.add(child);
                }
            }
        }
    }

    private List<Long> findSubordinateUserIds(Long userId) {
        Set<Long> result = new LinkedHashSet<>();
        ArrayDeque<Long> pending = new ArrayDeque<>();
        pending.add(userId);
        while (!pending.isEmpty()) {
            Long managerId = pending.removeFirst();
            List<Long> direct = jdbcClient.sql("""
                            select id
                            from sys_user
                            where manager_user_id = :managerId
                              and user_status = 1
                              and is_deleted = 0
                            union
                            select subordinate_user_id
                            from sys_user_relation
                            where manager_user_id = :managerId
                              and relation_status = 1
                              and is_deleted = 0
                            """)
                    .param("managerId", managerId)
                    .query(Long.class)
                    .list();
            for (Long subordinateId : direct) {
                if (result.add(subordinateId)) {
                    pending.add(subordinateId);
                }
            }
        }
        return List.copyOf(result);
    }

    private List<Long> findUsersInDeptIds(Set<Long> deptIds) {
        if (deptIds.isEmpty()) {
            return List.of();
        }
        return jdbcClient.sql("""
                        select distinct u.id
                        from sys_user u
                        left join sys_user_dept ud on ud.user_id = u.id
                          and ud.enabled = 1
                          and ud.is_deleted = 0
                        where u.is_deleted = 0
                          and u.user_status = 1
                          and (u.dept_id in (:deptIds) or ud.dept_id in (:deptIds))
                        order by u.id
                        """)
                .param("deptIds", deptIds)
                .query(Long.class)
                .list();
    }

    private List<ScopeRule> findRoleScopeRules(Long userId) {
        return jdbcClient.sql("""
                        select s.id, null as user_id, s.scope_type, s.dept_id, s.include_children,
                               s.user_id as target_user_id, s.enabled, null as remark
                        from sys_user_role ur
                        join sys_role r on r.id = ur.role_id and r.is_deleted = 0 and r.role_status = 1
                        join sys_role_data_scope s on s.role_id = r.id and s.is_deleted = 0 and s.enabled = 1
                        where ur.user_id = :userId and ur.is_deleted = 0
                        """)
                .param("userId", userId)
                .query(this::toScopeRule)
                .list();
    }

    private List<ScopeRule> findUserScopeRules(Long userId) {
        return jdbcClient.sql("""
                        select s.id, s.user_id, s.scope_type, s.dept_id, s.include_children,
                               s.target_user_id, s.enabled, s.remark
                        from sys_user_data_scope s
                        where s.user_id = :userId
                          and s.enabled = 1
                          and s.is_deleted = 0
                        """)
                .param("userId", userId)
                .query(this::toScopeRule)
                .list();
    }

    private UserBase findUser(Long userId) {
        return jdbcClient.sql("""
                        select id, dept_id from sys_user
                        where id = :userId and is_deleted = 0 and user_status = 1
                        """)
                .param("userId", userId)
                .query((rs, rowNum) -> new UserBase(rs.getLong("id"), rs.getLong("dept_id")))
                .optional()
                .orElseThrow(() -> new BusinessException(404, "user not found"));
    }

    private List<Long> findAllDeptIds() {
        return jdbcClient.sql("select id from sys_dept where is_deleted = 0 and dept_status = 1 order by id")
                .query(Long.class)
                .list();
    }

    private List<Long> findAllUserIds() {
        return jdbcClient.sql("select id from sys_user where is_deleted = 0 and user_status = 1 order by id")
                .query(Long.class)
                .list();
    }

    private ScopeRule toScopeRule(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new ScopeRule(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getString("scope_type"),
                rs.getLong("dept_id"),
                rs.getInt("include_children") == 1,
                rs.getLong("target_user_id"),
                rs.getInt("enabled") == 1,
                rs.getString("remark"));
    }

    private DataScopeConfigResponse toConfigResponse(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new DataScopeConfigResponse(
                rs.getLong("id"),
                getNullableLong(rs, "role_id"),
                getNullableLong(rs, "user_id"),
                rs.getString("scope_type"),
                rs.getLong("dept_id"),
                rs.getString("dept_name"),
                rs.getInt("include_children") == 1,
                rs.getLong("target_user_id"),
                rs.getString("target_username"),
                rs.getInt("enabled") == 1,
                rs.getString("remark"));
    }

    private Long getNullableLong(java.sql.ResultSet rs, String column) throws java.sql.SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private boolean softDelete(String table, Long id) {
        int updated = jdbcClient.sql("""
                        update %s
                        set is_deleted = 1, enabled = 0, update_time = current_timestamp
                        where id = :id and is_deleted = 0
                        """.formatted(table))
                .param("id", requireId(id, "id is required"))
                .update();
        return updated > 0;
    }

    private void validateTarget(String scopeType, Long deptId, Long targetUserId) {
        if (("CUSTOM_DEPT".equals(scopeType) || "DEPT".equals(scopeType) || "DEPT_AND_CHILDREN".equals(scopeType))
                && "CUSTOM_DEPT".equals(scopeType)
                && defaultLong(deptId) <= 0) {
            throw new BusinessException(400, "deptId is required");
        }
        if ("CUSTOM_USER".equals(scopeType) && defaultLong(targetUserId) <= 0) {
            throw new BusinessException(400, "targetUserId is required");
        }
    }

    private String normalizeScope(String scopeType) {
        if (scopeType == null || scopeType.isBlank()) {
            throw new BusinessException(400, "scopeType is required");
        }
        String value = scopeType.trim().toUpperCase();
        if (!VALID_SCOPES.contains(value)) {
            throw new BusinessException(400, "invalid scopeType");
        }
        return value;
    }

    private int legacyScopeType(String scopeType) {
        return switch (scopeType) {
            case "CUSTOM_DEPT", "DEPT", "DEPT_AND_CHILDREN" -> 1;
            case "CUSTOM_USER", "SELF", "SELF_AND_SUBORDINATE" -> 2;
            default -> 0;
        };
    }

    private Long requireUserId(Long userId) {
        return requireId(userId, "userId is required");
    }

    private Long requireId(Long id, String message) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, message);
        }
        return id;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private int boolInt(Boolean value) {
        return boolInt(value, false);
    }

    private int boolInt(Boolean value, boolean defaultValue) {
        return Boolean.TRUE.equals(value == null ? defaultValue : value) ? 1 : 0;
    }

    private void addPositive(Set<Long> values, Long value) {
        if (value != null && value > 0) {
            values.add(value);
        }
    }

    private record UserBase(Long id, Long deptId) {
    }

    private record ScopeRule(
            Long id,
            Long userId,
            String scopeType,
            Long deptId,
            Boolean includeChildren,
            Long targetUserId,
            Boolean enabled,
            String remark) {
    }
}
