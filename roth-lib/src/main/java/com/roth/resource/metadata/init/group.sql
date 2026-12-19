DELIMITER $$
CREATE PROCEDURE `update_group_descendants`(IN p_group_id BIGINT(20))
BEGIN
    DECLARE v_lineage VARCHAR(1024);
    DECLARE v_group_id BIGINT(20);
    DECLARE v_done INT DEFAULT 0;
    DECLARE c_children CURSOR FOR 
        SELECT group_id 
          FROM `group`
         WHERE parent_group_id = p_group_id;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    SELECT lineage
      INTO v_lineage
      FROM roth.`group`
     WHERE group_id = p_group_id;

    UPDATE roth.`group`
       SET lineage = ' '
     WHERE parent_group_id = p_group_id;

    OPEN c_children;
    fetch_loop: LOOP
        FETCH c_children INTO v_group_id;
        IF v_done THEN
            LEAVE fetch_loop;
        END IF;
        CALL update_group_descendants(v_group_id);
    END LOOP;
    CLOSE c_children;
END
$$
CREATE FUNCTION `get_group_sort`(p_group_id BIGINT(20)) RETURNS varchar(1024) CHARSET latin1
    READS SQL DATA
BEGIN
    DECLARE v_result VARCHAR(1024) DEFAULT '';
    DECLARE v_group_id BIGINT(20) DEFAULT p_group_id;
    DECLARE v_parent_group_id BIGINT(20);
    DECLARE v_group_name VARCHAR(50);

    REPEAT
        SELECT parent_group_id, group_name
          INTO v_parent_group_id, v_group_name
          FROM `group`
         WHERE group_id = v_group_id;

        SET v_result = CONCAT(RPAD(v_group_name, 50, ' '), v_result);
        SET v_group_id = v_parent_group_id;
    UNTIL v_parent_group_id IS NULL END REPEAT;

    RETURN v_result;
END
$$
CREATE TRIGGER `group_bi` BEFORE INSERT ON `group` FOR EACH ROW BEGIN
    IF NEW.parent_group_id IS NULL THEN
        SET NEW.lineage = CONCAT(' ', NEW.group_id, ' ');
    ELSE
        SET NEW.lineage = CONCAT((SELECT lineage FROM `group` WHERE group_id = NEW.parent_group_id), NEW.group_id, ' ');
    END IF;
END
$$
CREATE TRIGGER `group_bu` BEFORE UPDATE ON `group` FOR EACH ROW BEGIN
    IF NEW.parent_group_id IS NULL THEN
        SET NEW.lineage = CONCAT(' ', NEW.group_id, ' ');
    ELSE
        SET NEW.lineage = CONCAT((SELECT lineage FROM `group` WHERE group_id = NEW.parent_group_id), NEW.group_id, ' ');
    END IF;
END
$$
INSERT INTO `group`
   (group_name, domain_id, created_by, created_dts, updated_by, updated_dts)
VALUES
   ('System Admins', (SELECT domain_id FROM domain WHERE domain_name = 'default'),
    'SYSTEM', '2010-10-12 00:00:00', 'SYSTEM', '2010-10-12 00:00:00')
$$
UPDATE `group`
   SET lineage = NULL
 WHERE group_name = 'System Admins'