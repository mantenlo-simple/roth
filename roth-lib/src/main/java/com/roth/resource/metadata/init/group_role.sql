INSERT INTO group_role
   (group_id, role_id, created_by, created_dts)
SELECT (SELECT group_id FROM `group` WHERE group_name = 'System Admins') AS group_id,
       role_id,
       'SYSTEM',
       '2010-10-12 00:00:00'
  FROM role
 WHERE role_name IN ('manager_gui', 'SystemAdmin', 'SecurityAdmin', 'PortalAdmin', 'NewsAdmin')