package com.xianjin.spm.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xianjin.spm.system.entity.SysMenu;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 菜单表 Mapper。
 *
 * <p>WHY: 单表 CRUD 走 BaseMapper；当前用户菜单需要按 user_id 关联 sys_user_role + sys_role_menu，
 * 用 {@code @Select} 保留 JOIN SQL，避免 Service 层组装多步查询。</p>
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 按用户 ID 查询其可见菜单（去重，只取 visible=1, menu_status=1）。
     *
     * @param userId 用户 ID
     * @return 菜单实体列表，未排序的扁平列表
     */
    @Select("""
            select distinct m.id, m.parent_id, m.menu_code, m.menu_name, m.menu_type,
                   m.path, m.component, m.icon, m.permission_code, m.sort_no,
                   m.visible, m.menu_status,
                   m.create_by, m.update_by, m.create_time, m.update_time, m.version, m.is_deleted
            from sys_user_role ur
            join sys_role_menu rm on rm.role_id = ur.role_id and rm.is_deleted = 0
            join sys_menu m on m.id = rm.menu_id and m.is_deleted = 0
            where ur.user_id = #{userId}
              and ur.is_deleted = 0
              and m.menu_status = 1
              and m.visible = 1
              and m.menu_type != 3
            order by m.parent_id, m.sort_no, m.id
            """)
    List<SysMenu> findMenusByUserId(@Param("userId") Long userId);
}
