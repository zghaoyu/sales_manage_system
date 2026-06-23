package com.xianjin.spm.org.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xianjin.spm.org.dto.UserResponse;
import com.xianjin.spm.org.entity.SysUser;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户表 Mapper。
 *
 * <p>WHY: 简单单表 CRUD 走 BaseMapper；用户详情涉及 sys_dept、上级 sys_user 多表 JOIN，
 * 用 {@code @Select} 保留原 JOIN SQL。{@code null as role_codes} 占位保证 UserResponse
 * record 全字段可映射，角色编码由 findRoleCodesByUserId 单独查询填充。</p>
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 按用户 ID 查询用户详情（含部门、事业部、办事处、上级名称）。
     *
     * @param userId 用户 ID
     * @return 用户详情；不存在返回 null
     */
    @Select("""
            select u.id, u.employee_no, u.username, u.mobile, u.email, u.gender, u.position_name, u.job_title,
                   u.dept_id, d.dept_name as dept_name,
                   u.division_id, div_dept.dept_name as division_name,
                   u.office_id, office_dept.dept_name as office_name,
                   u.manager_user_id, manager.username as manager_username,
                   u.feishu_user_id, u.feishu_open_id, u.feishu_union_id, u.hr_user_id, u.user_status,
                   null as role_codes
            from sys_user u
            left join sys_dept d on d.id = u.dept_id and d.is_deleted = 0
            left join sys_dept div_dept on div_dept.id = u.division_id and div_dept.is_deleted = 0
            left join sys_dept office_dept on office_dept.id = u.office_id and office_dept.is_deleted = 0
            left join sys_user manager on manager.id = u.manager_user_id and manager.is_deleted = 0
            where u.id = #{userId} and u.is_deleted = 0
            limit 1
            """)
    UserResponse findUserDetailById(@Param("userId") Long userId);

    /**
     * 按关键字、部门、状态查询用户列表（最多 1000 条）。
     *
     * @param keyword 已包裹通配符的关键字，null 表示不过滤
     * @param deptId 部门 ID，null 表示不过滤
     * @param userStatus 用户状态，null 表示不过滤
     * @return 用户列表
     */
    @Select("""
            <script>
            select u.id, u.employee_no, u.username, u.mobile, u.email, u.gender, u.position_name, u.job_title,
                   u.dept_id, d.dept_name as dept_name,
                   u.division_id, div_dept.dept_name as division_name,
                   u.office_id, office_dept.dept_name as office_name,
                   u.manager_user_id, manager.username as manager_username,
                   u.feishu_user_id, u.feishu_open_id, u.feishu_union_id, u.hr_user_id, u.user_status,
                   null as role_codes
            from sys_user u
            left join sys_dept d on d.id = u.dept_id and d.is_deleted = 0
            left join sys_dept div_dept on div_dept.id = u.division_id and div_dept.is_deleted = 0
            left join sys_dept office_dept on office_dept.id = u.office_id and office_dept.is_deleted = 0
            left join sys_user manager on manager.id = u.manager_user_id and manager.is_deleted = 0
            where u.is_deleted = 0
            <if test="keyword != null and keyword != ''"> and (u.username like #{keyword} or u.employee_no like #{keyword} or u.mobile like #{keyword})</if>
            <if test="deptId != null"> and u.dept_id = #{deptId}</if>
            <if test="userStatus != null"> and u.user_status = #{userStatus}</if>
            <if test="scope == 'SELF'"> and u.id = #{currentUserId}</if>
            <if test="scope == 'OFFICE'"> and u.office_id = #{officeId}</if>
            <if test="scope == 'DIVISION'"> and u.division_id = #{divisionId}</if>
            <if test="scope == 'CUSTOM'">
                <choose>
                    <when test="customUserIds != null and customUserIds.size() > 0">
                        and u.id in
                        <foreach collection="customUserIds" item="customUserId" open="(" separator="," close=")">
                            #{customUserId}
                        </foreach>
                    </when>
                    <otherwise>
                        and 1 = 0
                    </otherwise>
                </choose>
            </if>
            order by u.id limit 1000
            </script>
            """)
    List<UserResponse> findUsers(@Param("keyword") String keyword,
                                 @Param("deptId") Long deptId,
                                 @Param("userStatus") Integer userStatus,
                                 @Param("scope") String scope,
                                 @Param("currentUserId") Long currentUserId,
                                 @Param("divisionId") Long divisionId,
                                 @Param("officeId") Long officeId,
                                 @Param("customUserIds") List<Long> customUserIds);

    /**
     * 查询用户已启用角色编码列表。
     *
     * @param userId 用户 ID
     * @return 角色编码列表
     */
    @Select("""
            select r.role_code
            from sys_user_role ur
            join sys_role r on r.id = ur.role_id
            where ur.user_id = #{userId}
              and ur.is_deleted = 0
              and r.is_deleted = 0
              and r.role_status = 1
            order by r.id
            """)
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);
}
