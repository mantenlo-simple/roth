INSERT INTO user_role
   (user_id, role_id, created_by, created_dts)
VALUES
   ((SELECT u.user_id 
       FROM user u
       JOIN domain d
         ON d.domain_id = u.domain_id
      WHERE u.username = 'admin' 
        AND d.domain_name = 'default'), 
    (SELECT role_id
       FROM role
      WHERE role_name = 'Authenticated'), 
    'SYSTEM', 
    '2010-10-12 00:00:00')