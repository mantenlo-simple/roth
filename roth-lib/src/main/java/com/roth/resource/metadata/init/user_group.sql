INSERT INTO user_group
   (user_id, group_id, created_by, created_dts)
SELECT u.user_id,
       g.group_id,
       'SYSTEM',
       '2010-10-12 00:00:00'
  FROM user u
  JOIN domain d
	ON d.domain_id = u.domain_id
  JOIN `group` g
    ON g.domain_id = d.domain_id
 WHERE u.username = 'admin'
   AND d.domain_name = 'default'
   AND g.group_name = 'System Admins'