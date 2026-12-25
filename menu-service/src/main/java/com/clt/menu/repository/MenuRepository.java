package com.clt.menu.repository;

import com.clt.menu.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MenuRepository extends JpaRepository<Menu, Integer> {

    interface MenuRow {
        Integer getId();

        Integer getParentId();

        String getName();

        String getPath();

        String getComponent();

        Integer getLevel();
    }

    interface ButtonRow {
        Integer getMenuId();

        String getCode();

        String getLabel();

        String getVariant();
    }

    /**
     * Walks the tree level by level (recursive CTE). `level` is the depth (1 = root);
     * `sort_key` is the sort_order path from the root, so rows come back depth-first in display order.
     */
    @Query(nativeQuery = true, value = """
            WITH RECURSIVE tree AS (
                SELECT m.id, m.parent_id, m.name, m.path, m.component, 1 AS lvl,
                       CAST(LPAD(CAST(m.sort_order AS TEXT), 5, '0') || '-' || CAST(m.id AS TEXT) AS TEXT) AS sort_key
                FROM menu m
                WHERE m.parent_id IS NULL AND m.is_active
                UNION ALL
                SELECT c.id, c.parent_id, c.name, c.path, c.component, t.lvl + 1,
                       t.sort_key || '/' || LPAD(CAST(c.sort_order AS TEXT), 5, '0') || '-' || CAST(c.id AS TEXT)
                FROM menu c
                JOIN tree t ON c.parent_id = t.id
                WHERE c.is_active
            )
            SELECT id AS "id", parent_id AS "parentId", name AS "name", path AS "path",
                   component AS "component", lvl AS "level"
            FROM tree
            ORDER BY sort_key
            """)
    List<MenuRow> findActiveTree();

    @Query(nativeQuery = true, value = """
            SELECT mb.menu_id AS "menuId", b.code AS "code", b.label AS "label", b.variant AS "variant"
            FROM menu_button mb
            JOIN button b ON b.id = mb.button_id
            WHERE mb.menu_id IN (:menuIds)
            ORDER BY mb.menu_id, mb.sort_order
            """)
    List<ButtonRow> findButtonsByMenuIds(@Param("menuIds") Collection<Integer> menuIds);
}
