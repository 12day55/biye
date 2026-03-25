INSERT INTO sys_dept (id, parent_id, dept_name, leader_name, phone, email, sort_no, enabled)
VALUES (1, 0, '生产技术部', '系统管理员', '13800000000', 'admin@power-ims.local', 1, 1)
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name);

INSERT INTO sys_post (id, post_name, post_code, sort_no, enabled, remark)
VALUES (1, '系统管理员', 'SYS_ADMIN', 1, 1, '初始化岗位')
ON DUPLICATE KEY UPDATE post_name = VALUES(post_name);

INSERT INTO sys_role (id, role_name, role_code, enabled, remark)
VALUES (1, '超级管理员', 'SUPER_ADMIN', 1, '初始化角色')
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name);

INSERT INTO sys_user (id, username, password_hash, real_name, phone, email, dept_id, post_id, avatar_url, status)
VALUES (1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员',
        '13800000000', 'admin@power-ims.local', 1, 1, 'https://example.com/avatar/admin.png', 'ENABLED')
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), status = VALUES(status);

INSERT INTO sys_user_role (user_id, role_id)
VALUES (1, 1)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO sys_menu (id, parent_id, menu_name, path, route_name, component, icon, permission_code, menu_type, hidden, keep_alive, sort_no, enabled)
VALUES
    (1, 0, '系统管理', '/system', 'SystemManage', 'layout.base', 'mdi:cog-outline', NULL, 'CATALOG', 0, 1, 1, 1),
    (2, 1, '菜单管理', '/system/menus', 'SystemMenus', 'views/system/menus/index', 'mdi:menu-open', 'system:menu:list', 'MENU', 0, 1, 1, 1),
    (3, 1, '部门管理', '/system/depts', 'SystemDepts', 'views/system/depts/index', 'mdi:office-building-outline', 'system:dept:list', 'MENU', 0, 1, 2, 1),
    (4, 1, '字典管理', '/system/dicts', 'SystemDicts', 'views/system/dicts/index', 'mdi:book-open-variant', 'system:dict:list', 'MENU', 0, 1, 3, 1),
    (5, 1, '日志查询', '/system/logs', 'SystemLogs', 'views/system/logs/index', 'mdi:file-document-outline', 'system:log:list', 'MENU', 0, 1, 4, 1),
    (6, 0, '监控中心', '/monitor', 'MonitorCenter', 'layout.base', 'mdi:chart-box-outline', NULL, 'CATALOG', 0, 1, 2, 1),
    (7, 6, '告警规则', '/monitor/alarm-rules', 'AlarmRules', 'views/monitor/alarm-rules/index', 'mdi:alarm-light-outline', 'monitor:alarm-rule:list', 'MENU', 0, 1, 1, 1);

INSERT INTO sys_role_menu (role_id, menu_id)
VALUES
    (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO sys_dict (dict_type, dict_code, dict_label, sort_no, enabled, remark)
VALUES
    ('user_status', 'ENABLED', '启用', 1, 1, '用户状态'),
    ('user_status', 'DISABLED', '停用', 2, 1, '用户状态'),
    ('device_status', 'RUNNING', '运行中', 1, 1, '设备状态'),
    ('device_status', 'STOPPED', '停机', 2, 1, '设备状态'),
    ('device_status', 'MAINTENANCE', '检修中', 3, 1, '设备状态'),
    ('defect_level', 'NORMAL', '一般', 1, 1, '缺陷等级'),
    ('defect_level', 'IMPORTANT', '重要', 2, 1, '缺陷等级'),
    ('defect_level', 'URGENT', '紧急', 3, 1, '缺陷等级'),
    ('defect_status', 'DRAFT', '草稿', 1, 1, '缺陷状态'),
    ('defect_status', 'SUBMITTED', '已提交', 2, 1, '缺陷状态'),
    ('defect_status', 'ASSIGNED', '已派工', 3, 1, '缺陷状态'),
    ('defect_status', 'PROCESSING', '处理中', 4, 1, '缺陷状态'),
    ('defect_status', 'WAIT_ACCEPT', '待验收', 5, 1, '缺陷状态'),
    ('defect_status', 'DONE', '已完成', 6, 1, '缺陷状态'),
    ('work_order_status', 'PROCESSING', '处理中', 1, 1, '工单状态'),
    ('work_order_status', 'WAIT_ACCEPT', '待验收', 2, 1, '工单状态'),
    ('work_order_status', 'DONE', '已完成', 3, 1, '工单状态'),
    ('accept_result', 'PASS', '通过', 1, 1, '验收结果'),
    ('accept_result', 'REJECT', '驳回', 2, 1, '验收结果'),
    ('doc_type', 'MANUAL', '说明书', 1, 1, '文档类型'),
    ('doc_type', 'DRAWING', '图纸', 2, 1, '文档类型'),
    ('doc_type', 'REPORT', '报告', 3, 1, '文档类型'),
    ('doc_type', 'OTHER', '其他', 4, 1, '文档类型'),
    ('ticket_type', 'WORK', '工作票', 1, 1, '票据类型'),
    ('ticket_type', 'OPERATE', '操作票', 2, 1, '票据类型'),
    ('ticket_status', 'DRAFT', '草稿', 1, 1, '票据状态'),
    ('ticket_status', 'PENDING', '待审批', 2, 1, '票据状态'),
    ('ticket_status', 'APPROVED', '已审批', 3, 1, '票据状态'),
    ('ticket_status', 'PERMITTED', '已许可', 4, 1, '票据状态'),
    ('ticket_status', 'EXECUTING', '执行中', 5, 1, '票据状态'),
    ('ticket_status', 'FINISHED', '已结束', 6, 1, '票据状态'),
    ('ticket_status', 'ARCHIVED', '已归档', 7, 1, '票据状态'),
    ('alarm_level', 'INFO', '提示', 1, 1, '告警等级'),
    ('alarm_level', 'WARN', '警告', 2, 1, '告警等级'),
    ('alarm_level', 'ERROR', '严重', 3, 1, '告警等级'),
    ('alarm_event_status', 'OPEN', '待处理', 1, 1, '告警事件状态'),
    ('alarm_event_status', 'ACK', '已确认', 2, 1, '告警事件状态'),
    ('alarm_event_status', 'CLOSED', '已关闭', 3, 1, '告警事件状态')
ON DUPLICATE KEY UPDATE dict_label = VALUES(dict_label), enabled = VALUES(enabled);
