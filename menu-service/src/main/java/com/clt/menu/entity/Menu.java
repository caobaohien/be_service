package com.clt.menu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Read-only mapping of the menu table (the tree itself is fetched with a recursive query, see MenuRepository). */
@Entity
@Table(name = "menu")
@Getter
@NoArgsConstructor
public class Menu {

    @Id
    private Integer id;

    @Column(name = "parent_id")
    private Integer parentId;

    private String name;
    private String path;
    private String component;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "is_active")
    private Boolean active;
}
