package com.xianjin.spm.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;

/**
 * 系统菜单实体，对应 sys_menu 表（邻接表 parent_id）。
 */
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    private Long parentId;
    private String menuCode;
    private String menuName;
    private Integer menuType;
    private String path;
    private String component;
    private String icon;
    private String permissionCode;
    private Integer sortNo;
    private Integer visible;
    private Integer menuStatus;

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getMenuCode() { return menuCode; }
    public void setMenuCode(String menuCode) { this.menuCode = menuCode; }
    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }
    public Integer getMenuType() { return menuType; }
    public void setMenuType(Integer menuType) { this.menuType = menuType; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getPermissionCode() { return permissionCode; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public Integer getVisible() { return visible; }
    public void setVisible(Integer visible) { this.visible = visible; }
    public Integer getMenuStatus() { return menuStatus; }
    public void setMenuStatus(Integer menuStatus) { this.menuStatus = menuStatus; }
}
