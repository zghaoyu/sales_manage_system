package com.xianjin.spm.system.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.system.dto.ApiPermissionResponse;
import com.xianjin.spm.system.dto.ApiPermissionSaveRequest;
import com.xianjin.spm.system.dto.ButtonApiMappingResponse;
import com.xianjin.spm.system.dto.ButtonResponse;
import com.xianjin.spm.system.dto.ButtonSaveRequest;
import com.xianjin.spm.system.dto.DictItemSaveRequest;
import com.xianjin.spm.system.dto.DictItemResponse;
import com.xianjin.spm.system.dto.MenuSaveRequest;
import com.xianjin.spm.system.dto.MenuTreeResponse;
import com.xianjin.spm.system.dto.RoleSaveRequest;
import com.xianjin.spm.system.dto.SysConfigResponse;
import com.xianjin.spm.system.dto.SysConfigSaveRequest;
import com.xianjin.spm.system.dto.UserDataScopeResponse;
import com.xianjin.spm.system.entity.SysApiPermission;
import com.xianjin.spm.system.entity.SysConfig;
import com.xianjin.spm.system.entity.SysDictItem;
import com.xianjin.spm.system.entity.SysDictType;
import com.xianjin.spm.system.entity.SysMenu;
import com.xianjin.spm.system.mapper.SysApiPermissionMapper;
import com.xianjin.spm.system.mapper.SysConfigMapper;
import com.xianjin.spm.system.mapper.SysDictItemMapper;
import com.xianjin.spm.system.mapper.SysDictTypeMapper;
import com.xianjin.spm.system.mapper.SysMenuMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * 系统服务只读数据访问层。
 *
 * <p>WHY: 多表读取（菜单/字典类型+项 JOIN）的内存组装、扁平→树形转换、
 * Entity→DTO 转换都集中在此，避免污染 Service 业务逻辑。</p>
 */
@Repository
public class SystemRepository {
    private final SysMenuMapper sysMenuMapper;
    private final SysDictTypeMapper sysDictTypeMapper;
    private final SysDictItemMapper sysDictItemMapper;
    private final SysConfigMapper sysConfigMapper;
    private final SysApiPermissionMapper sysApiPermissionMapper;
    private final JdbcClient jdbcClient;

    public SystemRepository(SysMenuMapper sysMenuMapper,
                            SysDictTypeMapper sysDictTypeMapper,
                            SysDictItemMapper sysDictItemMapper,
                            SysConfigMapper sysConfigMapper,
                            SysApiPermissionMapper sysApiPermissionMapper,
                            JdbcClient jdbcClient) {
        this.sysMenuMapper = sysMenuMapper;
        this.sysDictTypeMapper = sysDictTypeMapper;
        this.sysDictItemMapper = sysDictItemMapper;
        this.sysConfigMapper = sysConfigMapper;
        this.sysApiPermissionMapper = sysApiPermissionMapper;
        this.jdbcClient = jdbcClient;
    }

    /**
     * 查询全部启用菜单（用于系统后台菜单管理）。
     *
     * @return 菜单树
     */
    public List<MenuTreeResponse> findAllEnabledMenuTree() {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getMenuStatus, 1)
                .ne(SysMenu::getMenuType, 3)
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getSortNo)
                .orderByAsc(SysMenu::getId);
        return buildMenuTree(sysMenuMapper.selectList(wrapper));
    }

    /**
     * 查询当前用户菜单树。
     *
     * <p>边界: 当 userId 为空或 0 时返回空树，由 Service 决定是否回退到全量菜单。</p>
     *
     * @param userId 用户 ID
     * @return 菜单树
     */
    public List<MenuTreeResponse> findUserMenuTree(Long userId) {
        if (userId == null || userId <= 0) {
            return List.of();
        }
        return buildMenuTree(sysMenuMapper.findMenusByUserId(userId));
    }

    /**
     * 按字典类型查询字典项。
     *
     * @param dictCode 字典类型编码，null 返回全部启用字典项
     * @return 字典项列表
     */
    public List<DictItemResponse> findDictItems(String dictCode) {
        Map<String, String> typeNameMap = sysDictTypeMapper.selectList(
                new LambdaQueryWrapper<SysDictType>().eq(SysDictType::getDictStatus, 1))
                .stream()
                .collect(HashMap::new, (acc, t) -> acc.put(t.getDictCode(), t.getDictName()), HashMap::putAll);

        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getItemStatus, 1)
                .eq(dictCode != null && !dictCode.isBlank(), SysDictItem::getDictCode, dictCode)
                .orderByAsc(SysDictItem::getDictCode)
                .orderByAsc(SysDictItem::getSortNo)
                .orderByAsc(SysDictItem::getId);

        return sysDictItemMapper.selectList(wrapper).stream()
                .map(item -> new DictItemResponse(
                        item.getId(),
                        item.getDictCode(),
                        typeNameMap.getOrDefault(item.getDictCode(), item.getDictCode()),
                        item.getItemCode(),
                        item.getItemName(),
                        item.getSortNo(),
                        item.getItemStatus()))
                .toList();
    }

    /**
     * 查询全部启用系统参数。
     *
     * @return 系统参数列表
     */
    public List<SysConfigResponse> findEnabledConfigs() {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigStatus, 1)
                .orderByAsc(SysConfig::getConfigKey);
        return sysConfigMapper.selectList(wrapper).stream()
                .map(c -> new SysConfigResponse(c.getId(), c.getConfigKey(), c.getConfigValue(),
                        c.getConfigDesc(), c.getConfigStatus()))
                .toList();
    }

    /**
     * 按 key 查询单个系统参数。
     *
     * @param configKey 参数键
     * @return 参数；不存在或禁用时为空
     */
    public Optional<SysConfigResponse> findConfigByKey(String configKey) {
        if (configKey == null || configKey.isBlank()) {
            return Optional.empty();
        }
        SysConfig config = sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey)
                .eq(SysConfig::getConfigStatus, 1)
                .last("limit 1"));
        return Optional.ofNullable(config).map(c -> new SysConfigResponse(c.getId(), c.getConfigKey(),
                c.getConfigValue(), c.getConfigDesc(), c.getConfigStatus()));
    }

    /**
     * 查询接口权限列表。
     *
     * @param keyword 模糊关键字（接口编码/路径/名称）
     * @return 接口权限列表
     */
    public List<ApiPermissionResponse> findApiPermissions(String keyword) {
        LambdaQueryWrapper<SysApiPermission> wrapper = new LambdaQueryWrapper<SysApiPermission>()
                .eq(SysApiPermission::getApiStatus, 1)
                .orderByAsc(SysApiPermission::getApiPath);
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            wrapper.and(w -> w.like(SysApiPermission::getApiCode, like)
                    .or().like(SysApiPermission::getApiName, like)
                    .or().like(SysApiPermission::getApiPath, like));
        }
        return sysApiPermissionMapper.selectList(wrapper).stream()
                .map(a -> new ApiPermissionResponse(a.getId(), a.getApiCode(), a.getApiName(),
                        a.getHttpMethod(), a.getApiPath(), a.getPermissionCode(), a.getApiStatus()))
                .toList();
    }

    public Long saveMenu(MenuSaveRequest request) {
        SysMenu entity = new SysMenu();
        entity.setId(request.id());
        entity.setParentId(defaultLong(request.parentId()));
        entity.setMenuCode(request.menuCode());
        entity.setMenuName(request.menuName());
        entity.setMenuType(defaultInt(request.menuType(), 1));
        entity.setPath(request.path());
        entity.setComponent(request.component());
        entity.setIcon(request.icon());
        entity.setPermissionCode(request.permissionCode());
        entity.setSortNo(defaultInt(request.sortNo(), 0));
        entity.setVisible(defaultInt(request.visible(), 1));
        entity.setMenuStatus(defaultInt(request.menuStatus(), 1));
        if (entity.getId() == null) {
            sysMenuMapper.insert(entity);
        } else {
            sysMenuMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteMenu(Long id) {
        return sysMenuMapper.deleteById(id) > 0;
    }

    /**
     * 查询指定菜单下的按钮列表（用于按钮权限管理）。
     *
     * @param menuId 父菜单 ID，null 或 0 返回全部按钮
     * @return 按钮列表
     */
    public List<ButtonResponse> findButtonsByMenuId(Long menuId) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getMenuType, 3)
                .eq(SysMenu::getMenuStatus, 1)
                .eq(menuId != null && menuId > 0, SysMenu::getParentId, menuId)
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getSortNo)
                .orderByAsc(SysMenu::getId);
        return sysMenuMapper.selectList(wrapper).stream()
                .map(m -> new ButtonResponse(
                        m.getId(), m.getParentId(), m.getMenuCode(), m.getMenuName(),
                        m.getPermissionCode(), m.getSortNo(), m.getMenuStatus()))
                .toList();
    }

    /**
     * 保存按钮（强制 menu_type=3）。
     *
     * @param request 按钮保存请求
     * @return 按钮 ID
     */
    public Long saveButton(ButtonSaveRequest request) {
        SysMenu entity = new SysMenu();
        entity.setId(request.id());
        entity.setParentId(defaultLong(request.parentId()));
        entity.setMenuCode(request.menuCode());
        entity.setMenuName(request.menuName());
        entity.setMenuType(3);
        entity.setPermissionCode(request.permissionCode());
        entity.setSortNo(defaultInt(request.sortNo(), 0));
        entity.setVisible(0);
        entity.setMenuStatus(defaultInt(request.menuStatus(), 1));
        if (entity.getId() == null) {
            sysMenuMapper.insert(entity);
        } else {
            sysMenuMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteButton(Long id) {
        return sysMenuMapper.deleteById(id) > 0;
    }

    /**
     * 查询角色已授权的按钮菜单 ID 列表。
     *
     * @param roleId 角色 ID
     * @return 按钮菜单 ID 列表
     */
    public List<Long> findRoleButtonIds(Long roleId) {
        return jdbcClient.sql("""
                        select rm.menu_id
                        from sys_role_menu rm
                        join sys_menu m on m.id = rm.menu_id and m.is_deleted = 0
                        where rm.role_id = :roleId
                          and rm.is_deleted = 0
                          and m.menu_type = 3
                        order by rm.menu_id
                        """)
                .param("roleId", roleId)
                .query(Long.class)
                .list();
    }

    /**
     * 根据按钮菜单 ID 列表，通过 btn_button_api_mapping 表查询对应的 API 权限 ID。
     *
     * <p>WHY: 角色授权按钮时，自动关联对应的 API 权限，实现按钮+API 联合授权。</p>
     *
     * @param buttonMenuIds 按钮菜单 ID 列表
     * @return 对应的 API 权限 ID 列表（去重）
     */
    public List<Long> findApiIdsByButtonMenuIds(List<Long> buttonMenuIds) {
        if (buttonMenuIds == null || buttonMenuIds.isEmpty()) {
            return List.of();
        }
        Set<Long> ids = distinctPositiveIds(buttonMenuIds);
        if (ids.isEmpty()) {
            return List.of();
        }
        // Build IN clause placeholders dynamically
        StringBuilder sql = new StringBuilder("""
                select distinct a.id
                from btn_button_api_mapping bam
                join sys_api_permission a on a.permission_code = bam.api_code and a.is_deleted = 0
                join sys_menu m on m.permission_code = bam.button_code and m.is_deleted = 0
                where bam.is_deleted = 0
                  and m.id in (
                """);
        String[] placeholders = new String[ids.size()];
        int i = 0;
        for (Long id : ids) {
            placeholders[i++] = ":id" + i;
            sql.append(":id").append(i);
            if (i < ids.size()) {
                sql.append(", ");
            }
        }
        sql.append(") order by a.id");

        var params = jdbcClient.sql(sql.toString());
        i = 0;
        for (Long id : ids) {
            params = params.param("id" + (++i), id);
        }
        return params.query(Long.class).list();
    }

    /**
     * 查询全部按钮-API映射关系（含按钮名称和API名称）。
     *
     * @return 映射关系列表
     */
    public List<ButtonApiMappingResponse> findAllButtonApiMappings() {
        return jdbcClient.sql("""
                select bam.button_code, m.menu_name as button_name,
                       bam.api_code, a.api_name
                from btn_button_api_mapping bam
                left join sys_menu m on m.permission_code = bam.button_code and m.is_deleted = 0
                left join sys_api_permission a on a.permission_code = bam.api_code and a.is_deleted = 0
                where bam.is_deleted = 0
                order by bam.button_code, bam.sort_no, bam.id
                """)
                .query((rs, rowNum) -> new ButtonApiMappingResponse(
                        rs.getString("button_code"),
                        rs.getString("button_name"),
                        rs.getString("api_code"),
                        rs.getString("api_name")))
                .list();
    }

    /**
     * 统计已有按钮菜单数量（用于批量初始化判断是否需要执行）。
     *
     * @return 已有 menu_type=3 的按钮数量
     */
    public int countExistingButtons() {
        Long count = jdbcClient.sql("""
                select count(*)
                from sys_menu
                where menu_type = 3 and is_deleted = 0
                """)
                .query(Long.class)
                .single();
        return count != null ? count.intValue() : 0;
    }

    public Long saveDictItem(DictItemSaveRequest request) {
        SysDictItem entity = new SysDictItem();
        entity.setId(request.id());
        entity.setDictCode(request.dictCode());
        entity.setItemCode(request.itemCode());
        entity.setItemName(request.itemName());
        entity.setSortNo(defaultInt(request.sortNo(), 0));
        entity.setItemStatus(defaultInt(request.itemStatus(), 1));
        if (entity.getId() == null) {
            sysDictItemMapper.insert(entity);
        } else {
            sysDictItemMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteDictItem(Long id) {
        return sysDictItemMapper.deleteById(id) > 0;
    }

    public Long saveConfig(SysConfigSaveRequest request) {
        SysConfig entity = new SysConfig();
        entity.setId(request.id());
        entity.setConfigKey(request.configKey());
        entity.setConfigValue(request.configValue());
        entity.setConfigDesc(request.configDesc());
        entity.setConfigStatus(defaultInt(request.configStatus(), 1));
        if (entity.getId() == null) {
            sysConfigMapper.insert(entity);
        } else {
            sysConfigMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteConfig(Long id) {
        return sysConfigMapper.deleteById(id) > 0;
    }

    public Long saveApiPermission(ApiPermissionSaveRequest request) {
        SysApiPermission entity = new SysApiPermission();
        entity.setId(request.id());
        entity.setApiCode(request.apiCode());
        entity.setApiName(request.apiName());
        entity.setHttpMethod(request.httpMethod());
        entity.setApiPath(request.apiPath());
        entity.setPermissionCode(request.permissionCode());
        entity.setApiStatus(defaultInt(request.apiStatus(), 1));
        if (entity.getId() == null) {
            sysApiPermissionMapper.insert(entity);
        } else {
            sysApiPermissionMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteApiPermission(Long id) {
        return sysApiPermissionMapper.deleteById(id) > 0;
    }

    public Long saveRole(RoleSaveRequest request) {
        Long id = request.id();
        if (id == null) {
            jdbcClient.sql("""
                            insert into sys_role (role_code, role_name, role_type, data_scope, role_status, remark)
                            values (:roleCode, :roleName, :roleType, :dataScope, :roleStatus, :remark)
                            on duplicate key update role_name = values(role_name),
                                                    role_type = values(role_type),
                                                    data_scope = values(data_scope),
                                                    role_status = values(role_status),
                                                    remark = values(remark),
                                                    is_deleted = 0,
                                                    update_time = current_timestamp
                            """)
                    .param("roleCode", request.roleCode())
                    .param("roleName", request.roleName())
                    .param("roleType", defaultInt(request.roleType(), 3))
                    .param("dataScope", defaultInt(request.dataScope(), 1))
                    .param("roleStatus", defaultInt(request.roleStatus(), 1))
                    .param("remark", request.remark())
                    .update();
            Long savedId = jdbcClient.sql("""
                            select id from sys_role
                            where role_code = :roleCode and is_deleted = 0
                            """)
                    .param("roleCode", request.roleCode())
                    .query(Long.class)
                    .single();
            return savedId == null ? 0L : savedId;
        }
        jdbcClient.sql("""
                        update sys_role
                        set role_code = :roleCode,
                            role_name = :roleName,
                            role_type = :roleType,
                            data_scope = :dataScope,
                            role_status = :roleStatus,
                            remark = :remark,
                            update_time = current_timestamp
                        where id = :id and is_deleted = 0
                        """)
                .param("id", id)
                .param("roleCode", request.roleCode())
                .param("roleName", request.roleName())
                .param("roleType", defaultInt(request.roleType(), 3))
                .param("dataScope", defaultInt(request.dataScope(), 1))
                .param("roleStatus", defaultInt(request.roleStatus(), 1))
                .param("remark", request.remark())
                .update();
        return id;
    }

    public boolean deleteRole(Long id) {
        return jdbcClient.sql("""
                        update sys_role
                        set is_deleted = 1, role_status = 0, update_time = current_timestamp
                        where id = :id and is_deleted = 0
                        """)
                .param("id", id)
                .update() > 0;
    }

    public List<Long> findRoleMenuIds(Long roleId) {
        return jdbcClient.sql("""
                        select menu_id
                        from sys_role_menu
                        where role_id = :roleId and is_deleted = 0
                        order by menu_id
                        """)
                .param("roleId", roleId)
                .query(Long.class)
                .list();
    }

    public List<Long> findRoleApiIds(Long roleId) {
        return jdbcClient.sql("""
                        select api_id
                        from sys_role_api
                        where role_id = :roleId and is_deleted = 0
                        order by api_id
                        """)
                .param("roleId", roleId)
                .query(Long.class)
                .list();
    }

    public boolean roleExists(Long roleId) {
        Long count = jdbcClient.sql("""
                        select count(*)
                        from sys_role
                        where id = :roleId and is_deleted = 0 and role_status = 1
                        """)
                .param("roleId", roleId)
                .query(Long.class)
                .single();
        return count != null && count > 0;
    }

    public void replaceRoleMenus(Long roleId, List<Long> menuIds) {
        jdbcClient.sql("""
                        update sys_role_menu
                        set is_deleted = 1, update_time = current_timestamp
                        where role_id = :roleId and is_deleted = 0
                        """)
                .param("roleId", roleId)
                .update();
        for (Long menuId : distinctPositiveIds(menuIds)) {
            jdbcClient.sql("""
                            insert into sys_role_menu (role_id, menu_id)
                            values (:roleId, :menuId)
                            on duplicate key update is_deleted = 0, update_time = current_timestamp
                            """)
                    .param("roleId", roleId)
                    .param("menuId", menuId)
                    .update();
        }
    }

    public void replaceRoleApis(Long roleId, List<Long> apiIds) {
        jdbcClient.sql("""
                        update sys_role_api
                        set is_deleted = 1, update_time = current_timestamp
                        where role_id = :roleId and is_deleted = 0
                        """)
                .param("roleId", roleId)
                .update();
        for (Long apiId : distinctPositiveIds(apiIds)) {
            jdbcClient.sql("""
                            insert into sys_role_api (role_id, api_id)
                            values (:roleId, :apiId)
                            on duplicate key update is_deleted = 0, update_time = current_timestamp
                            """)
                    .param("roleId", roleId)
                    .param("apiId", apiId)
                    .update();
        }
    }

    public void assignRoleDataScope(Long roleId, int dataScope, List<Long> deptIds, List<Long> userIds) {
        jdbcClient.sql("""
                        update sys_role
                        set data_scope = :dataScope, update_time = current_timestamp
                        where id = :roleId and is_deleted = 0
                        """)
                .param("roleId", roleId)
                .param("dataScope", dataScope)
                .update();
        jdbcClient.sql("""
                        update sys_data_scope
                        set is_deleted = 1, update_time = current_timestamp
                        where role_id = :roleId and is_deleted = 0
                        """)
                .param("roleId", roleId)
                .update();
        if (dataScope != 5) {
            return;
        }
        for (Long deptId : distinctPositiveIds(deptIds)) {
            upsertDataScope(roleId, 1, deptId, 0L);
        }
        for (Long userId : distinctPositiveIds(userIds)) {
            upsertDataScope(roleId, 2, 0L, userId);
        }
    }

    public UserDataScopeResponse findUserDataScope(Long userId) {
        return new UserDataScopeResponse(
                userId,
                findUserDataScopeTargetIds(userId, 1),
                findUserDataScopeTargetIds(userId, 2),
                findSubordinateUserIds(userId));
    }

    public boolean userExists(Long userId) {
        Long count = jdbcClient.sql("""
                        select count(*)
                        from sys_user
                        where id = :userId and is_deleted = 0 and user_status = 1
                        """)
                .param("userId", userId)
                .query(Long.class)
                .single();
        return count != null && count > 0;
    }

    public void replaceUserDataScope(Long userId, List<Long> deptIds, List<Long> userIds) {
        jdbcClient.sql("""
                        update sys_user_data_scope
                        set is_deleted = 1, update_time = current_timestamp
                        where owner_user_id = :userId and is_deleted = 0
                        """)
                .param("userId", userId)
                .update();
        for (Long deptId : distinctPositiveIds(deptIds)) {
            upsertUserDataScope(userId, 1, deptId, 0L);
        }
        for (Long visibleUserId : distinctPositiveIds(userIds)) {
            upsertUserDataScope(userId, 2, 0L, visibleUserId);
        }
    }

    public void replaceUserRoles(Long userId, List<Long> roleIds) {
        jdbcClient.sql("""
                        update sys_user_role
                        set is_deleted = 1, update_time = current_timestamp
                        where user_id = :userId and is_deleted = 0
                        """)
                .param("userId", userId)
                .update();
        for (Long roleId : distinctPositiveIds(roleIds)) {
            if (!roleExists(roleId)) {
                continue;
            }
            jdbcClient.sql("""
                            insert into sys_user_role (user_id, role_id)
                            values (:userId, :roleId)
                            on duplicate key update is_deleted = 0, update_time = current_timestamp
                            """)
                    .param("userId", userId)
                    .param("roleId", roleId)
                    .update();
        }
    }

    private List<Long> findUserDataScopeTargetIds(Long userId, int scopeType) {
        String targetColumn = scopeType == 1 ? "dept_id" : "user_id";
        return jdbcClient.sql("""
                        select %s
                        from sys_user_data_scope
                        where owner_user_id = :userId
                          and scope_type = :scopeType
                          and is_deleted = 0
                        order by %s
                        """.formatted(targetColumn, targetColumn))
                .param("userId", userId)
                .param("scopeType", scopeType)
                .query(Long.class)
                .list();
    }

    private List<Long> findSubordinateUserIds(Long userId) {
        return jdbcClient.sql("""
                        select id
                        from sys_user
                        where manager_user_id = :userId
                          and user_status = 1
                          and is_deleted = 0
                        order by id
                        """)
                .param("userId", userId)
                .query(Long.class)
                .list();
    }

    private void upsertUserDataScope(Long ownerUserId, int scopeType, Long deptId, Long userId) {
        jdbcClient.sql("""
                        insert into sys_user_data_scope (owner_user_id, scope_type, dept_id, user_id)
                        values (:ownerUserId, :scopeType, :deptId, :userId)
                        on duplicate key update is_deleted = 0, update_time = current_timestamp
                        """)
                .param("ownerUserId", ownerUserId)
                .param("scopeType", scopeType)
                .param("deptId", deptId)
                .param("userId", userId)
                .update();
    }

    private void upsertDataScope(Long roleId, int scopeType, Long deptId, Long userId) {
        jdbcClient.sql("""
                        insert into sys_data_scope (role_id, scope_type, dept_id, user_id)
                        values (:roleId, :scopeType, :deptId, :userId)
                        on duplicate key update is_deleted = 0, update_time = current_timestamp
                        """)
                .param("roleId", roleId)
                .param("scopeType", scopeType)
                .param("deptId", deptId)
                .param("userId", userId)
                .update();
    }

    private List<MenuTreeResponse> buildMenuTree(List<SysMenu> rows) {
        Map<Long, MutableNode> nodeMap = new LinkedHashMap<>();
        for (SysMenu menu : rows) {
            nodeMap.put(menu.getId(), new MutableNode(menu, new ArrayList<>()));
        }
        List<MutableNode> roots = new ArrayList<>();
        for (MutableNode node : nodeMap.values()) {
            MutableNode parent = nodeMap.get(node.menu().getParentId());
            // 边界: parent_id 不在结果集（被过滤或脏数据）时按根节点处理。
            if (parent == null) {
                roots.add(node);
            } else {
                parent.children().add(node);
            }
        }
        return roots.stream().map(this::toResponse).toList();
    }

    private MenuTreeResponse toResponse(MutableNode node) {
        SysMenu m = node.menu();
        return new MenuTreeResponse(
                m.getId(), m.getParentId(), m.getMenuCode(), m.getMenuName(), m.getMenuType(),
                m.getPath(), m.getComponent(), m.getIcon(), m.getPermissionCode(),
                m.getSortNo(), m.getVisible(), m.getMenuStatus(),
                node.children().stream().map(this::toResponse).toList());
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    private Set<Long> distinctPositiveIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        Set<Long> normalized = new LinkedHashSet<>();
        for (Long id : ids) {
            if (id != null && id > 0) {
                normalized.add(id);
            }
        }
        return normalized;
    }

    private record MutableNode(SysMenu menu, List<MutableNode> children) {
    }
}
