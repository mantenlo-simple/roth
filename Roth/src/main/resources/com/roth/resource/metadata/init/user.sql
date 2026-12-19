INSERT INTO user
   (user_id, username, domain_id, password, x509_thumbprint, name, active, protect, expire_dts, locked, locked_dts, created_by, created_dts, updated_by, updated_dts)
VALUES
   ('1', 'admin', '1', 'b109f3bbbc244eb82441917ed06d618b9008dd09b3befd1b5e07394c706a8bb980b1d7785e5976ec049b46df5f1326af5a2ea6d103fd07c95385ffab0cacbc86', NULL, 'Administrator', 'Y', 'Y', NULL, 'N', NULL, 'admin@default', '2010-10-12T00:00:00', 'admin@default', '2010-10-12T00:00:00')
;
DELIMITER $$
CREATE DEFINER = CURRENT_USER TRIGGER user_bi
BEFORE INSERT ON user
FOR EACH ROW
BEGIN
	IF NEW.alias IS NOT NULL AND EXISTS
       (SELECT 1
          FROM user
		 WHERE alias = NEW.alias
		UNION ALL
	    SELECT 1
          FROM user
		 WHERE domain_id =
               (SELECT domain_id
                  FROM domain
				 WHERE domain_name = 'default')
		   AND username = NEW.alias)
	THEN
		SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'The alias provided is not available.';
    END IF;
END
$$
CREATE DEFINER = CURRENT_USER TRIGGER user_bu
BEFORE UPDATE ON user
FOR EACH ROW
BEGIN
	IF NEW.alias IS NOT NULL AND EXISTS
       (SELECT 1
          FROM user
		 WHERE user_id != NEW.user_id
           AND alias = NEW.alias
		UNION ALL
	    SELECT 1
          FROM user
		 WHERE domain_id =
               (SELECT domain_id
                  FROM domain
				 WHERE domain_name = 'default')
		   AND username = NEW.alias)
	THEN
		SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'The alias provided is not available.';
    END IF;
END