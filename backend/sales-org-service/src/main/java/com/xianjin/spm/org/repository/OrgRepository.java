package com.xianjin.spm.org.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.org.dto.DeptNodeResponse;
import com.xianjin.spm.org.dto.FeishuDeptSyncRequest;
import com.xianjin.spm.org.dto.FeishuOrgSyncRequest;
import com.xianjin.spm.org.dto.FeishuOrgSyncResponse;
import com.xianjin.spm.org.dto.FeishuUserSyncRequest;
import com.xianjin.spm.org.dto.RoleResponse;
import com.xianjin.spm.org.dto.UserResponse;
import com.xianjin.spm.org.entity.SysDept;
import com.xianjin.spm.org.entity.SysRole;
import com.xianjin.spm.org.entity.SysUser;
import com.xianjin.spm.org.mapper.SysDeptMapper;
import com.xianjin.spm.org.mapper.SysRoleMapper;
import com.xianjin.spm.org.mapper.SysUserMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * 组织用户只读数据访问层。
 *
 * <p>WHY: 持久层已迁移到 MyBatis-Plus；本类作为适配层，封装多表 JOIN 查询、部门树内存组装
 * 和角色编码二次查询，向上保持与 OrgService 的原方法契约不变。</p>
 */
@Repository
public class OrgRepository {
    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysRoleMapper sysRoleMapper;
    private final JdbcClient jdbcClient;

    public OrgRepository(SysUserMapper sysUserMapper,
                         SysDeptMapper sysDeptMapper,
                         SysRoleMapper sysRoleMapper,
                         JdbcClient jdbcClient) {
        this.sysUserMapper = sysUserMapper;
        this.sysDeptMapper = sysDeptMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.jdbcClient = jdbcClient;
    }

    /**
     * 按用户 ID 查询用户详情。
     *
     * @param userId 用户 ID
     * @return 用户详情；用户不存在时为空
     */
    public Optional<UserResponse> findUserById(Long userId) {
        return Optional.ofNullable(sysUserMapper.findUserDetailById(userId)).map(this::withRoles);
    }

    /**
     * 查询用户列表。
     *
     * <p>边界: 当前飞书组织规模小于 1000 人，保留上限避免误调用时无限拉取。</p>
     *
     * @param keyword 用户名、工号或手机号关键字
     * @param deptId 部门 ID
     * @param userStatus 用户状态
     * @return 用户列表
     */
    public List<UserResponse> findUsers(String keyword, Long deptId, Integer userStatus) {
        return findUsers(keyword, deptId, userStatus, null);
    }

    public List<UserResponse> findUsers(String keyword, Long deptId, Integer userStatus, DataPermission permission) {
        String likeKeyword = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim() + "%";
        DataPermission safePermission = permission == null
                ? new DataPermission(0L, DataScope.ALL, 0L, 0L, List.of())
                : permission;
        return sysUserMapper.findUsers(
                        likeKeyword,
                        deptId,
                        userStatus,
                        safeScope(safePermission).name(),
                        safePermission.userId(),
                        safePermission.divisionId(),
                        safePermission.officeId(),
                        safePermission.customUserIds())
                .stream()
                .map(this::withRoles)
                .toList();
    }

    /**
     * 查询部门树。
     *
     * <p>WHY: 数据库只存 parent_id 邻接表，前端需要树形结构；这里在内存里组装树，
     * 不改变数据库结构。</p>
     *
     * @return 部门树
     */
    public List<DeptNodeResponse> findDeptTree() {
        return buildDeptTree(null);
    }

    public List<DeptNodeResponse> findDeptTree(DataPermission permission) {
        if (permission == null || safeScope(permission) == DataScope.ALL || safeScope(permission) == DataScope.MARKETING) {
            return buildDeptTree(null);
        }
        Set<Long> visibleDeptIds = new HashSet<>();
        for (UserResponse user : findUsers(null, null, null, permission)) {
            addPositive(visibleDeptIds, user.deptId());
            addPositive(visibleDeptIds, user.officeId());
            addPositive(visibleDeptIds, user.divisionId());
        }
        addPositive(visibleDeptIds, permission.officeId());
        addPositive(visibleDeptIds, permission.divisionId());
        return buildDeptTree(visibleDeptIds);
    }

    public List<DeptNodeResponse> findDeptChildren(Long parentId, DataPermission permission) {
        long safeParentId = parentId == null ? 0L : parentId;
        List<DeptNodeResponse> visibleTree = findDeptTree(permission);
        if (safeParentId == 0L) {
            return visibleTree.stream().map(this::withoutNestedChildren).toList();
        }
        return findNode(visibleTree, safeParentId)
                .map(node -> node.children().stream().map(this::withoutNestedChildren).toList())
                .orElse(List.of());
    }

    private List<DeptNodeResponse> buildDeptTree(Set<Long> visibleDeptIds) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<SysDept>()
                .orderByAsc(SysDept::getParentId)
                .orderByAsc(SysDept::getSortNo)
                .orderByAsc(SysDept::getId);
        List<SysDept> rows = sysDeptMapper.selectList(wrapper);
        if (visibleDeptIds != null) {
            includeAncestors(rows, visibleDeptIds);
        }

        Map<Long, MutableDeptNode> nodeMap = new LinkedHashMap<>();
        for (SysDept dept : rows) {
            if (visibleDeptIds == null || visibleDeptIds.contains(dept.getId())) {
                nodeMap.put(dept.getId(), new MutableDeptNode(dept, new ArrayList<>()));
            }
        }

        List<MutableDeptNode> roots = new ArrayList<>();
        for (MutableDeptNode node : nodeMap.values()) {
            MutableDeptNode parent = nodeMap.get(node.dept().getParentId());
            // 边界: parent_id 不存在时按根节点处理，避免脏数据导致整棵树构建失败。
            if (parent == null) {
                roots.add(node);
            } else {
                parent.children().add(node);
            }
        }
        return roots.stream().map(this::toDeptNode).toList();
    }

    /**
     * 查询角色列表。
     *
     * @return 角色列表
     */
    public List<RoleResponse> findRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getId);
        return sysRoleMapper.selectList(wrapper).stream().map(this::toRoleResponse).toList();
    }

    public FeishuOrgSyncResponse syncFeishuOrg(FeishuOrgSyncRequest request) {
        int deptCreated = 0;
        int deptUpdated = 0;
        for (FeishuDeptSyncRequest dept : safeDepartments(request)) {
            UpsertResult result = upsertDept(dept);
            deptCreated += result.created() ? 1 : 0;
            deptUpdated += result.created() ? 0 : 1;
        }

        int userCreated = 0;
        int userUpdated = 0;
        for (FeishuUserSyncRequest user : safeUsers(request)) {
            UpsertResult result = upsertUser(user);
            userCreated += result.created() ? 1 : 0;
            userUpdated += result.created() ? 0 : 1;
        }
        return new FeishuOrgSyncResponse(deptCreated, deptUpdated, userCreated, userUpdated);
    }

    private UserResponse withRoles(UserResponse user) {
        List<String> roleCodes = sysUserMapper.findRoleCodesByUserId(user.id());
        return new UserResponse(
                user.id(), user.employeeNo(), user.username(), user.mobile(), user.email(),
                user.gender(), user.positionName(), user.jobTitle(), user.deptId(), user.deptName(),
                user.divisionId(), user.divisionName(), user.officeId(), user.officeName(),
                user.managerUserId(), user.managerUsername(), user.feishuUserId(), user.feishuOpenId(),
                user.feishuUnionId(), user.hrUserId(), user.userStatus(), roleCodes);
    }

    private DeptNodeResponse toDeptNode(MutableDeptNode node) {
        SysDept dept = node.dept();
        return new DeptNodeResponse(
                dept.getId(), dept.getDeptCode(), dept.getDeptName(), dept.getParentId(), dept.getDeptType(),
                dept.getLeaderUserId(), dept.getSortNo(), dept.getDeptStatus(),
                dept.getFeishuDeptId(), dept.getHrDeptId(),
                node.children().size(),
                node.children().stream().map(this::toDeptNode).toList());
    }

    private DeptNodeResponse withoutNestedChildren(DeptNodeResponse node) {
        return new DeptNodeResponse(
                node.id(), node.deptCode(), node.deptName(), node.parentId(), node.deptType(),
                node.leaderUserId(), node.sortNo(), node.deptStatus(), node.feishuDeptId(), node.hrDeptId(),
                node.childCount(), List.of());
    }

    private Optional<DeptNodeResponse> findNode(List<DeptNodeResponse> nodes, Long id) {
        for (DeptNodeResponse node : nodes) {
            if (node.id() != null && node.id().equals(id)) {
                return Optional.of(node);
            }
            Optional<DeptNodeResponse> child = findNode(node.children(), id);
            if (child.isPresent()) {
                return child;
            }
        }
        return Optional.empty();
    }

    private RoleResponse toRoleResponse(SysRole role) {
        return new RoleResponse(
                role.getId(), role.getRoleCode(), role.getRoleName(), role.getRoleType(),
                role.getDataScope(), role.getRoleStatus(), role.getRemark());
    }

    private void includeAncestors(List<SysDept> rows, Set<Long> visibleDeptIds) {
        Map<Long, SysDept> deptById = new LinkedHashMap<>();
        for (SysDept dept : rows) {
            deptById.put(dept.getId(), dept);
        }
        Set<Long> pending = new HashSet<>(visibleDeptIds);
        while (!pending.isEmpty()) {
            Long deptId = pending.iterator().next();
            pending.remove(deptId);
            SysDept dept = deptById.get(deptId);
            if (dept == null) {
                continue;
            }
            Long parentId = dept.getParentId();
            if (parentId != null && parentId > 0 && visibleDeptIds.add(parentId)) {
                pending.add(parentId);
            }
        }
    }

    private DataScope safeScope(DataPermission permission) {
        return permission.scope() == null ? DataScope.SELF : permission.scope();
    }

    private void addPositive(Set<Long> values, Long value) {
        if (value != null && value > 0) {
            values.add(value);
        }
    }

    private UpsertResult upsertDept(FeishuDeptSyncRequest request) {
        SysDept entity = findDeptForSync(request.feishuDeptId(), request.deptCode()).orElseGet(SysDept::new);
        boolean created = entity.getId() == null;
        entity.setDeptCode(request.deptCode().trim());
        entity.setDeptName(request.deptName().trim());
        entity.setParentId(resolveParentId(request));
        entity.setDeptType(defaultInt(request.deptType(), inferDeptType(request.deptName(), entity.getParentId())));
        entity.setLeaderUserId(defaultLong(request.leaderUserId()));
        entity.setSortNo(defaultInt(request.sortNo(), 0));
        entity.setDeptStatus(defaultInt(request.deptStatus(), 1));
        entity.setFeishuDeptId(blankToNull(request.feishuDeptId()));
        if (created) {
            sysDeptMapper.insert(entity);
        } else {
            sysDeptMapper.updateById(entity);
        }
        return new UpsertResult(created, entity.getId());
    }

    private UpsertResult upsertUser(FeishuUserSyncRequest request) {
        SysUser entity = findUserForSync(request).orElseGet(SysUser::new);
        boolean created = entity.getId() == null;
        Long deptId = resolveDeptId(request);
        DeptScope scope = resolveDeptScope(deptId);
        entity.setEmployeeNo(request.employeeNo().trim());
        entity.setUsername(request.username().trim());
        entity.setMobile(blankToNull(request.mobile()));
        entity.setEmail(blankToNull(request.email()));
        entity.setGender(defaultInt(request.gender(), 0));
        entity.setPositionName(blankToNull(request.positionName()));
        entity.setJobTitle(blankToNull(request.jobTitle()));
        entity.setDeptId(deptId);
        entity.setDivisionId(scope.divisionId());
        entity.setOfficeId(scope.officeId());
        entity.setManagerUserId(resolveManagerUserId(request.managerEmployeeNo()));
        entity.setFeishuUserId(blankToNull(request.feishuUserId()));
        entity.setFeishuOpenId(blankToNull(request.feishuOpenId()));
        entity.setFeishuUnionId(blankToNull(request.feishuUnionId()));
        entity.setUserStatus(defaultInt(request.userStatus(), 1));
        if (created) {
            sysUserMapper.insert(entity);
        } else {
            sysUserMapper.updateById(entity);
        }
        refreshSyncedUserRoles(entity);
        return new UpsertResult(created, entity.getId());
    }

    private void refreshSyncedUserRoles(SysUser user) {
        if (user == null || user.getId() == null || user.getId() <= 0) {
            return;
        }
        jdbcClient.sql("""
                        update sys_user_role ur
                        join sys_role r on r.id = ur.role_id
                        set ur.is_deleted = 1, ur.update_time = current_timestamp
                        where ur.user_id = :userId
                          and ur.is_deleted = 0
                          and r.role_code in (
                            'ROLE_SALES_DIRECTOR',
                            'ROLE_OFFICE_MANAGER',
                            'ROLE_DIVISION_DIRECTOR',
                            'ROLE_MARKETING_MANAGER'
                          )
                        """)
                .param("userId", user.getId())
                .update();
        String roleCode = inferredRoleCode(user);
        if (!hasText(roleCode)) {
            return;
        }
        jdbcClient.sql("""
                        insert into sys_user_role (user_id, role_id)
                        select :userId, r.id
                        from sys_role r
                        where r.role_code = :roleCode
                          and r.role_status = 1
                          and r.is_deleted = 0
                        limit 1
                        on duplicate key update is_deleted = 0, update_time = current_timestamp
                        """)
                .param("userId", user.getId())
                .param("roleCode", roleCode)
                .update();
    }

    private String inferredRoleCode(SysUser user) {
        String deptPath = deptPath(user.getDeptId());
        String title = firstText(user.getJobTitle(), user.getPositionName(), "");
        if (containsAny(deptPath, "营销管理部")) {
            return containsAny(title, "负责人", "总监", "经理", "部长") ? "ROLE_MARKETING_MANAGER" : null;
        }
        if (!containsAny(deptPath, "饮料事业一部", "饮料事业二部", "夜经济事业一部", "夜经济事业二部", "测试事业部A", "测试事业部B")) {
            return null;
        }
        if (containsAny(title, "事业部总监", "总监")) {
            return "ROLE_DIVISION_DIRECTOR";
        }
        if (containsAny(title, "办事处经理", "办事处负责人", "经理", "负责人", "代管")) {
            return "ROLE_OFFICE_MANAGER";
        }
        if (containsAny(title, "销售主任", "销售专员", "业务", "销管")) {
            return "ROLE_SALES_DIRECTOR";
        }
        return null;
    }

    private Optional<SysDept> findDeptForSync(String feishuDeptId, String deptCode) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDeptCode, deptCode);
        if (hasText(feishuDeptId)) {
            wrapper.or().eq(SysDept::getFeishuDeptId, feishuDeptId.trim());
        }
        wrapper.last("limit 1");
        return Optional.ofNullable(sysDeptMapper.selectOne(wrapper));
    }

    private Optional<SysUser> findUserForSync(FeishuUserSyncRequest request) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmployeeNo, request.employeeNo());
        if (hasText(request.feishuUserId())) {
            wrapper.or().eq(SysUser::getFeishuUserId, request.feishuUserId().trim());
        }
        if (hasText(request.feishuOpenId())) {
            wrapper.or().eq(SysUser::getFeishuOpenId, request.feishuOpenId().trim());
        }
        if (hasText(request.feishuUnionId())) {
            wrapper.or().eq(SysUser::getFeishuUnionId, request.feishuUnionId().trim());
        }
        wrapper.last("limit 1");
        return Optional.ofNullable(sysUserMapper.selectOne(wrapper));
    }

    private Long resolveParentId(FeishuDeptSyncRequest request) {
        if (request.parentId() != null) {
            return request.parentId();
        }
        if (!hasText(request.parentFeishuDeptId())) {
            return 0L;
        }
        String parent = request.parentFeishuDeptId().trim();
        if ("0".equals(parent)) {
            return 0L;
        }
        return Optional.ofNullable(sysDeptMapper.selectOne(new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getFeishuDeptId, parent)
                        .or()
                        .eq(SysDept::getDeptCode, parent)
                        .last("limit 1")))
                .map(SysDept::getId)
                .orElse(0L);
    }

    private Long resolveDeptId(FeishuUserSyncRequest request) {
        if (request.deptId() != null) {
            return request.deptId();
        }
        if (!hasText(request.feishuDeptId())) {
            return 0L;
        }
        String dept = request.feishuDeptId().trim();
        return Optional.ofNullable(sysDeptMapper.selectOne(new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getFeishuDeptId, dept)
                        .or()
                        .eq(SysDept::getDeptCode, dept)
                        .last("limit 1")))
                .map(SysDept::getId)
                .orElse(0L);
    }

    private DeptScope resolveDeptScope(Long deptId) {
        if (deptId == null || deptId <= 0) {
            return new DeptScope(0L, 0L);
        }
        Long divisionId = 0L;
        Long officeId = 0L;
        Long currentId = deptId;
        Set<Long> visited = new HashSet<>();
        while (currentId != null && currentId > 0 && visited.add(currentId)) {
            SysDept dept = sysDeptMapper.selectById(currentId);
            if (dept == null) {
                break;
            }
            if (Integer.valueOf(3).equals(dept.getDeptType()) && officeId == 0L) {
                officeId = dept.getId();
            }
            if (Integer.valueOf(2).equals(dept.getDeptType())) {
                divisionId = dept.getId();
                break;
            }
            currentId = dept.getParentId();
        }
        return new DeptScope(divisionId, officeId);
    }

    private Long resolveManagerUserId(String managerEmployeeNo) {
        if (!hasText(managerEmployeeNo)) {
            return 0L;
        }
        return Optional.ofNullable(sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getEmployeeNo, managerEmployeeNo.trim())
                        .last("limit 1")))
                .map(SysUser::getId)
                .orElse(0L);
    }

    private List<FeishuDeptSyncRequest> safeDepartments(FeishuOrgSyncRequest request) {
        return request.departments() == null ? List.of() : request.departments();
    }

    private List<FeishuUserSyncRequest> safeUsers(FeishuOrgSyncRequest request) {
        return request.users() == null ? List.of() : request.users();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String blankToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    private Integer inferDeptType(String deptName, Long parentId) {
        String name = deptName == null ? "" : deptName.trim();
        if (containsAny(name, "事业一部", "事业二部", "事业部A", "事业部B", "夜经济事业", "饮料事业")) {
            return 2;
        }
        if (containsAny(name, "办事处")) {
            return 3;
        }
        return parentId == null || parentId == 0L ? 1 : 4;
    }

    private String deptPath(Long deptId) {
        if (deptId == null || deptId <= 0) {
            return "";
        }
        List<String> names = new ArrayList<>();
        Long currentId = deptId;
        Set<Long> visited = new HashSet<>();
        while (currentId != null && currentId > 0 && visited.add(currentId)) {
            SysDept dept = sysDeptMapper.selectById(currentId);
            if (dept == null) {
                break;
            }
            names.add(dept.getDeptName());
            currentId = dept.getParentId();
        }
        return String.join("/", names);
    }

    private boolean containsAny(String text, String... fragments) {
        if (text == null || text.isBlank()) {
            return false;
        }
        for (String fragment : fragments) {
            if (fragment != null && !fragment.isBlank() && text.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private record MutableDeptNode(SysDept dept, List<MutableDeptNode> children) {
    }

    private record UpsertResult(boolean created, Long id) {
    }

    private record DeptScope(Long divisionId, Long officeId) {
    }
}
