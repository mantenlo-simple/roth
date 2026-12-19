WITH FUNCTION get_vc(p_owner IN VARCHAR2, p_table IN VARCHAR2, p_col IN VARCHAR2) 
RETURN VARCHAR2 IS
    v_long LONG;
    v_vc   VARCHAR2(4000);
BEGIN
    SELECT data_default INTO v_long 
      FROM all_tab_columns 
     WHERE owner = p_owner AND table_name = p_table AND column_name = p_col;
    v_vc := v_long;
    RETURN v_vc;
END;
SELECT get_vc(owner, table_name, column_name) AS column_default,
       owner || '.' || table_name AS table_id, 
       column_id AS column_sequence, 
       LOWER(column_name) AS column_name,
       data_type || 
       CASE WHEN data_type = 'DATE' THEN '' 
            WHEN data_type = 'NUMBER' AND data_length = 22 AND data_precision IS NULL THEN '' 
            ELSE '(' || TO_CHAR(NVL(data_precision, data_length)) ||
			            CASE WHEN NVL(data_scale, 0) = 0 THEN '' ELSE ',' || TO_CHAR(data_scale) END || ')' 
            END AS column_type, 
       DECODE(nullable, 'N', 'NOT NULL', 'NULL') AS null_constraint
  FROM all_tab_columns 
 WHERE owner = SUBSTR({1}, 1, INSTR({1}, '.') - 1)
   AND table_name = SUBSTR({1}, INSTR({1}, '.', -1) + 1)
 ORDER BY column_id