DELIMITER $$
CREATE PROCEDURE `move_book_content`(p_book_id BIGINT(20), p_sequence BIGINT(20), p_move INT)
BEGIN
    DECLARE v_book_id BIGINT(20);
    DECLARE v_portlet_id BIGINT(20);
    DECLARE v_seq_max BIGINT(20);

    SELECT MAX(sequence)
      INTO v_seq_max
      FROM (SELECT sequence
              FROM book
             WHERE parent_book_id = p_book_id
             UNION ALL
            SELECT sequence
              FROM page
             WHERE book_id = p_book_id) seq;

    IF (p_sequence + p_move >= 0) AND 
       (v_seq_max IS NOT NULL) AND 
       (p_sequence + p_move <= v_seq_max)
    THEN
        SELECT MAX(book_id)
          INTO v_book_id
          FROM book
         WHERE parent_book_id = p_book_Id
           AND sequence = p_sequence;

        SELECT MAX(portlet_id)
          INTO v_portlet_id
          FROM page
         WHERE book_id = p_book_Id
           AND sequence = p_sequence;

        UPDATE book
           SET sequence = p_sequence
         WHERE parent_book_id = p_book_id
           AND sequence = p_sequence + p_move;

        UPDATE page
           SET sequence = p_sequence
         WHERE book_id = p_book_id
           AND sequence = p_sequence + p_move;

        UPDATE book
           SET sequence = p_sequence + p_move
         WHERE book_id = v_book_id;

        UPDATE page
           SET sequence = p_sequence + p_move
         WHERE book_id = p_book_id
           AND portlet_id = v_portlet_id;
    END IF;
END
$$
CREATE PROCEDURE `update_book_descendants`(IN p_book_id BIGINT(20))
BEGIN
    DECLARE v_lineage VARCHAR(1024);
    DECLARE v_book_id BIGINT(20);
    DECLARE v_done INT DEFAULT 0;
    DECLARE c_children CURSOR FOR 
        SELECT book_id 
          FROM book
         WHERE parent_book_id = p_book_id;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    SELECT lineage
      INTO v_lineage
      FROM book
     WHERE book_id = p_book_id;

    UPDATE book
       SET lineage = ' '
     WHERE parent_book_id = p_book_id;

    OPEN c_children;
    fetch_loop: LOOP
        FETCH c_children INTO v_book_id;
        IF v_done THEN
            LEAVE fetch_loop;
        END IF;
        CALL update_book_descendants(v_book_id);
    END LOOP;
    CLOSE c_children;
END
$$
CREATE FUNCTION `get_book_sort`(p_book_id BIGINT(20)) RETURNS varchar(1024) CHARSET latin1
    READS SQL DATA
BEGIN
    DECLARE v_result VARCHAR(1024) DEFAULT '';
    DECLARE v_book_id BIGINT(20) DEFAULT p_book_id;
    DECLARE v_parent_book_id BIGINT(20);
    DECLARE v_book_name VARCHAR(50);

    REPEAT
        SELECT parent_book_id, book_name
          INTO v_parent_book_id, v_book_name
          FROM book
         WHERE book_id = v_book_id;

        SET v_result = CONCAT(RPAD(v_book_name, 50, ' '), v_result);
        SET v_book_id = v_parent_book_id;
    UNTIL v_parent_book_id IS NULL END REPEAT;

    RETURN v_result;
END
$$
CREATE TRIGGER `book_bi` BEFORE INSERT ON `book` FOR EACH ROW BEGIN
    IF NEW.parent_book_id IS NULL THEN
        SET NEW.lineage = CONCAT(' ', NEW.book_id, ' ');
    ELSE
        SET NEW.lineage = CONCAT((SELECT lineage FROM book WHERE book_id = NEW.parent_book_id), NEW.book_id, ' ');
    END IF;
END
$$
CREATE TRIGGER `book_bu` BEFORE UPDATE ON `book` FOR EACH ROW BEGIN
    IF NEW.parent_book_id IS NULL THEN
        SET NEW.lineage = CONCAT(' ', NEW.book_id, ' ');
    ELSE
        SET NEW.lineage = CONCAT((SELECT lineage FROM book WHERE book_id = NEW.parent_book_id), NEW.book_id, ' ');
    END IF;
END