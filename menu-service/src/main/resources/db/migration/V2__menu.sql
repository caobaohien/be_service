-- Menu tree (self-referencing), reusable button catalog and the buttons enabled per menu.
-- Flyway versions are global across modules: V1 = identity, V2 = menu. Next module continues from V3.
CREATE TABLE menu (
    id         SERIAL       PRIMARY KEY,
    parent_id  INT          REFERENCES menu (id) ON DELETE CASCADE,
    name       VARCHAR(100) NOT NULL,
    path       VARCHAR(200) UNIQUE,          -- route; NULL for group nodes
    component  VARCHAR(100),                 -- key of the FE page component; NULL for group nodes
    sort_order INT          NOT NULL DEFAULT 0,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_menu_parent ON menu (parent_id);

-- Buttons shared by many menus (create, delete, ...). The FE maps `code` to a handler.
CREATE TABLE button (
    id      SERIAL       PRIMARY KEY,
    code    VARCHAR(50)  NOT NULL UNIQUE,
    label   VARCHAR(100) NOT NULL,
    variant VARCHAR(20)  NOT NULL DEFAULT 'default'   -- default | primary | danger
);

CREATE TABLE menu_button (
    menu_id    INT NOT NULL REFERENCES menu (id)   ON DELETE CASCADE,
    button_id  INT NOT NULL REFERENCES button (id) ON DELETE CASCADE,
    sort_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (menu_id, button_id)
);

-- Seed: "Quản lý đơn hàng" > "Danh sách đơn hàng" with create/delete buttons
INSERT INTO menu (name, sort_order) VALUES ('Quản lý đơn hàng', 1);

INSERT INTO menu (parent_id, name, path, component, sort_order)
SELECT id, 'Danh sách đơn hàng', '/orders', 'OrderListPage', 1
FROM menu WHERE name = 'Quản lý đơn hàng' AND parent_id IS NULL;

INSERT INTO button (code, label, variant) VALUES
    ('create', 'Create', 'primary'),
    ('delete', 'Delete', 'danger');

INSERT INTO menu_button (menu_id, button_id, sort_order)
SELECT m.id, b.id, CASE b.code WHEN 'create' THEN 1 ELSE 2 END
FROM menu m CROSS JOIN button b
WHERE m.path = '/orders' AND b.code IN ('create', 'delete');
