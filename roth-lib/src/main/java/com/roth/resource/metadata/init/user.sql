DELIMITER $$
INSERT INTO user
   (username, domain_id, password, x509_thumbprint, name, active, protect, expire_dts, locked, locked_dts, created_by, created_dts, updated_by, updated_dts)
VALUES
   ('admin',
    (SELECT domain_id FROM domain WHERE domain_name = 'default'),
    'b109f3bbbc244eb82441917ed06d618b9008dd09b3befd1b5e07394c706a8bb980b1d7785e5976ec049b46df5f1326af5a2ea6d103fd07c95385ffab0cacbc86',
    NULL, 'Administrator', 'Y', 'Y', NULL, 'N', NULL, 'SYSTEM', '2010-10-12 00:00:00', 'admin@default', '2010-10-12 00:00:00')
$$
CREATE TRIGGER `user_bi` BEFORE INSERT ON `user` FOR EACH ROW BEGIN
    IF NEW.alias IS NOT NULL AND EXISTS
       (SELECT 1
          FROM user
         WHERE alias = NEW.alias
         UNION ALL
        SELECT 1
          FROM user u
          JOIN domain d
            ON d.domain_id = u.domain_id
         WHERE d.domain_name = 'default'
           AND username = NEW.alias)
    THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'The alias provided is not available.';
    END IF;
END
$$
CREATE TRIGGER `roth`.`user_ai` AFTER INSERT ON `user` FOR EACH ROW
BEGIN
	INSERT INTO user_role
       (user_id, role_id, created_by, created_dts)
	VALUES
       (NEW.user_id, (SELECT role_id FROM role WHERE role_name = 'Authenticated'), NEW.created_by, NEW.created_dts);
END
$$
CREATE TRIGGER `user_bu` BEFORE UPDATE ON `user` FOR EACH ROW BEGIN
    IF NEW.alias IS NOT NULL AND EXISTS
       (SELECT 1
          FROM user
         WHERE user_id != NEW.user_id
           AND alias = NEW.alias
         UNION ALL
        SELECT 1
          FROM user u
          JOIN domain d
            ON d.domain_id = u.domain_id
         WHERE d.domain_name = 'default'
           AND u.username = NEW.alias)
    THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'The alias provided is not available.';
    END IF;
END