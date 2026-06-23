package com.xianjin.spm.auth.repository;

import com.xianjin.spm.auth.dto.UserSummary;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * 认证服务使用的用户和权限只读查询。
 *
 * <p>WHY: auth 只需要登录态和权限摘要，不负责组织管理；因此只从 sys_user、
 * sys_user_role、sys_role、sys_menu、sys_api_permission 等表读取必要字段。</p>
 */
@Repository
public class AuthUserRepository {
    private final JdbcClient jdbcClient;

    public AuthUserRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * 查询第一个启用用户。
     *
     * <p>边界: 仅用于飞书登录 mock 阶段；真实飞书登录应按 employee_no 查用户。</p>
     *
     * @return 第一个启用用户；不存在时为空
     */
    public Optional<UserSummary> findFirstEnabledUser() {
        return jdbcClient.sql("""
                        select id, employee_no, username, mobile, dept_id, division_id, office_id
                        from sys_user
                        where user_status = 1 and is_deleted = 0
                        order by id
                        limit 1
                        """)
                .query(this::mapUserSummary)
                .optional();
    }

    /**
     * 按手机号查询启用用户。
     *
     * @param mobile 手机号
     * @return 用户摘要；不存在时为空
     */
    public Optional<UserSummary> findByMobile(String mobile) {
        return jdbcClient.sql("""
                        select id, employee_no, username, mobile, dept_id, division_id, office_id
                        from sys_user
                        where mobile = :mobile and user_status = 1 and is_deleted = 0
                        limit 1
                        """)
                .param("mobile", mobile)
                .query(this::mapUserSummary)
                .optional();
    }

    public Optional<UserSummary> findByEmployeeNo(String employeeNo) {
        return jdbcClient.sql("""
                        select id, employee_no, username, mobile, dept_id, division_id, office_id
                        from sys_user
                        where employee_no = :employeeNo and user_status = 1 and is_deleted = 0
                        limit 1
                        """)
                .param("employeeNo", employeeNo)
                .query(this::mapUserSummary)
                .optional();
    }

    public Optional<UserSummary> findByFeishuIdentity(String feishuUserId, String feishuOpenId, String feishuUnionId) {
        return jdbcClient.sql("""
                        select id, employee_no, username, mobile, dept_id, division_id, office_id
                        from sys_user
                        where user_status = 1 and is_deleted = 0
                          and (
                            (:feishuUserId is not null and feishu_user_id = :feishuUserId)
                            or (:feishuOpenId is not null and feishu_open_id = :feishuOpenId)
                            or (:feishuUnionId is not null and feishu_union_id = :feishuUnionId)
                          )
                        order by id
                        limit 1
                        """)
                .param("feishuUserId", blankToNull(feishuUserId))
                .param("feishuOpenId", blankToNull(feishuOpenId))
                .param("feishuUnionId", blankToNull(feishuUnionId))
                .query(this::mapUserSummary)
                .optional();
    }

    /**
     * 按用户 ID 查询启用用户。
     *
     * @param userId 用户 ID
     * @return 用户摘要；不存在时为空
     */
    public Optional<UserSummary> findById(Long userId) {
        return jdbcClient.sql("""
                        select id, employee_no, username, mobile, dept_id, division_id, office_id
                        from sys_user
                        where id = :userId and user_status = 1 and is_deleted = 0
                        limit 1
                        """)
                .param("userId", userId)
                .query(this::mapUserSummary)
                .optional();
    }

    public void updateFeishuLoginInfo(Long userId, String feishuUserId, String feishuOpenId, String feishuUnionId) {
        jdbcClient.sql("""
                        update sys_user
                        set feishu_user_id = coalesce(:feishuUserId, feishu_user_id),
                            feishu_open_id = coalesce(:feishuOpenId, feishu_open_id),
                            feishu_union_id = coalesce(:feishuUnionId, feishu_union_id),
                            last_login_time = current_timestamp,
                            update_time = current_timestamp
                        where id = :userId and is_deleted = 0
                        """)
                .param("userId", userId)
                .param("feishuUserId", blankToNull(feishuUserId))
                .param("feishuOpenId", blankToNull(feishuOpenId))
                .param("feishuUnionId", blankToNull(feishuUnionId))
                .update();
    }

    /**
     * 查询用户角色编码。
     *
     * @param userId 用户 ID
     * @return 角色编码列表
     */
    public List<String> findRoleCodes(Long userId) {
        return jdbcClient.sql("""
                        select r.role_code
                        from sys_user_role ur
                        join sys_role r on r.id = ur.role_id
                        where ur.user_id = :userId
                          and ur.is_deleted = 0
                          and r.is_deleted = 0
                          and r.role_status = 1
                        order by r.id
                        """)
                .param("userId", userId)
                .query(String.class)
                .list();
    }

    /**
     * 查询用户可见菜单编码。
     *
     * @param userId 用户 ID
     * @return 菜单编码列表
     */
    public List<String> findMenuCodes(Long userId) {
        return jdbcClient.sql("""
                        select distinct m.menu_code
                        from sys_user_role ur
                        join sys_role_menu rm on rm.role_id = ur.role_id
                        join sys_menu m on m.id = rm.menu_id
                        where ur.user_id = :userId
                          and ur.is_deleted = 0
                          and rm.is_deleted = 0
                          and m.is_deleted = 0
                          and m.menu_status = 1
                        order by m.menu_code
                        """)
                .param("userId", userId)
                .query(String.class)
                .list();
    }

    /**
     * 查询用户按钮权限编码。
     *
     * @param userId 用户 ID
     * @return 按钮权限编码列表
     */
    public List<String> findButtonCodes(Long userId) {
        return jdbcClient.sql("""
                        select distinct m.permission_code
                        from sys_user_role ur
                        join sys_role_menu rm on rm.role_id = ur.role_id
                        join sys_menu m on m.id = rm.menu_id
                        where ur.user_id = :userId
                          and ur.is_deleted = 0
                          and rm.is_deleted = 0
                          and m.is_deleted = 0
                          and m.menu_status = 1
                          and m.menu_type = 3
                          and m.permission_code is not null
                          and m.permission_code <> ''
                        order by m.permission_code
                        """)
                .param("userId", userId)
                .query(String.class)
                .list();
    }

    /**
     * 查询用户接口权限编码。
     *
     * @param userId 用户 ID
     * @return 接口权限编码列表
     */
    public List<String> findApiPermissions(Long userId) {
        return jdbcClient.sql("""
                        select distinct a.permission_code
                        from sys_user_role ur
                        join sys_role_api ra on ra.role_id = ur.role_id
                        join sys_api_permission a on a.id = ra.api_id
                        where ur.user_id = :userId
                          and ur.is_deleted = 0
                          and ra.is_deleted = 0
                          and a.is_deleted = 0
                          and a.api_status = 1
                        order by a.permission_code
                        """)
                .param("userId", userId)
                .query(String.class)
                .list();
    }

    public List<Long> findCustomUserIds(Long userId) {
        String userScopeUnion = userDataScopeTableExists() ? """
                        union
                        select distinct u.id
                        from sys_user_data_scope uds
                        join sys_user u on u.is_deleted = 0 and u.user_status = 1
                         and (
                           (uds.scope_type = 1 and uds.dept_id > 0 and u.dept_id = uds.dept_id)
                           or (uds.scope_type = 2 and uds.user_id > 0 and u.id = uds.user_id)
                         )
                        where uds.owner_user_id = :userId
                          and uds.is_deleted = 0
                        """ : "";
        return jdbcClient.sql("""
                        select distinct visible_user_id
                        from (
                          select :userId as visible_user_id
                          union
                          select id as visible_user_id
                          from sys_user
                          where manager_user_id = :userId
                            and user_status = 1
                            and is_deleted = 0
                          union
                          select subordinate_user_id as visible_user_id
                          from sys_user_relation
                          where manager_user_id = :userId
                            and relation_status = 1
                            and is_deleted = 0
                          union
                          select distinct u.id as visible_user_id
                          from sys_user_role ur
                          join sys_role r on r.id = ur.role_id
                          join sys_data_scope ds on ds.role_id = r.id and ds.is_deleted = 0
                          join sys_user u on u.is_deleted = 0 and u.user_status = 1
                           and (
                             (ds.scope_type = 1 and ds.dept_id > 0 and u.dept_id = ds.dept_id)
                             or (ds.scope_type = 2 and ds.user_id > 0 and u.id = ds.user_id)
                           )
                          where ur.user_id = :userId
                            and ur.is_deleted = 0
                            and r.is_deleted = 0
                            and r.role_status = 1
                            and r.data_scope = 5
                          %s
                        ) visible
                        order by visible_user_id
                        """.formatted(userScopeUnion))
                .param("userId", userId)
                .query(Long.class)
                .list();
    }

    /**
     * 查询用户数据权限范围。
     *
     * <p>WHY: 多角色不能直接按数字取最大值，CUSTOM(5) 不应覆盖 ALL(4)。
     * 这里显式使用业务优先级：ALL > MARKETING > CUSTOM > DIVISION > OFFICE > SELF。</p>
     *
     * @param userId 用户 ID
     * @return 数据权限范围：SELF、OFFICE、DIVISION、MARKETING、ALL、CUSTOM
     */
    public String findDataScope(Long userId) {
        String userCustomPriority = userDataScopeTableExists() ? """
                          union all
                          select 90
                          where exists (
                            select 1 from sys_user_data_scope uds
                            where uds.owner_user_id = :userId and uds.is_deleted = 0
                          )
                        """ : "";
        Integer priority = jdbcClient.sql("""
                        select coalesce(max(priority), 10)
                        from (
                          select case r.data_scope
                            when 4 then 100
                            when 6 then 95
                            when 5 then 90
                              when 3 then 80
                              when 2 then 70
                              else 10
                          end as priority
                          from sys_user_role ur
                          join sys_role r on r.id = ur.role_id
                          where ur.user_id = :userId
                            and ur.is_deleted = 0
                            and r.is_deleted = 0
                            and r.role_status = 1
                          union all
                          select 90
                          where exists (
                            select 1 from sys_user u
                            where u.manager_user_id = :userId
                              and u.user_status = 1
                              and u.is_deleted = 0
                          )
                          %s
                        ) p
                        """.formatted(userCustomPriority))
                .param("userId", userId)
                .query(Integer.class)
                .single();
        return switch (priority == null ? 10 : priority) {
            case 100 -> "ALL";
            case 95 -> "MARKETING";
            case 90 -> "CUSTOM";
            case 80 -> "DIVISION";
            case 70 -> "OFFICE";
            default -> "SELF";
        };
    }

    private UserSummary mapUserSummary(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new UserSummary(
                rs.getLong("id"),
                rs.getString("employee_no"),
                rs.getString("username"),
                rs.getString("mobile"),
                rs.getLong("dept_id"),
                rs.getLong("division_id"),
                rs.getLong("office_id")
        );
    }

    private boolean userDataScopeTableExists() {
        Long count = jdbcClient.sql("""
                        select count(*)
                        from information_schema.tables
                        where table_schema = database()
                          and table_name = 'sys_user_data_scope'
                        """)
                .query(Long.class)
                .single();
        return count != null && count > 0;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
