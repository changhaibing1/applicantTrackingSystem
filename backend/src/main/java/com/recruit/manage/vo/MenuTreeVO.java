package com.recruit.manage.vo;

import com.recruit.manage.entity.SysMenu;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树VO
 * 用于返回层级结构的菜单数据，支持前端树形组件渲染
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class MenuTreeVO {

    /**
     * 菜单ID
     */
    private Long menuId;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型：1菜单 2按钮
     */
    private Integer menuType;

    /**
     * 权限标识
     */
    private String perms;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 是否可见：0可见 1隐藏
     */
    private Integer visible;

    /**
     * 子菜单列表
     */
    private List<MenuTreeVO> children = new ArrayList<>();

    /**
     * 从实体类构建VO
     * 
     * @param menu 菜单实体
     * @return 菜单树VO
     */
    public static MenuTreeVO fromEntity(SysMenu menu) {
        MenuTreeVO vo = new MenuTreeVO();
        vo.setMenuId(menu.getMenuId());
        vo.setParentId(menu.getParentId());
        vo.setMenuName(menu.getMenuName());
        vo.setMenuType(menu.getMenuType());
        vo.setPerms(menu.getPerms());
        vo.setSort(menu.getSort());
        vo.setVisible(menu.getVisible());
        return vo;
    }

    /**
     * 判断是否为根菜单
     * 
     * @return true表示根菜单，false表示非根菜单
     */
    public boolean isRoot() {
        return parentId == null || parentId == 0;
    }

    /**
     * 判断是否为叶子节点（无子菜单）
     * 
     * @return true表示叶子节点，false表示非叶子节点
     */
    public boolean isLeaf() {
        return children == null || children.isEmpty();
    }
}
