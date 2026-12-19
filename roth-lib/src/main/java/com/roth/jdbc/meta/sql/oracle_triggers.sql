WITH FUNCTION get_vc(p_owner IN VARCHAR2, p_table IN VARCHAR2) 
RETURN VARCHAR2 IS
    v_long LONG;
    v_vc   VARCHAR2(4000);
BEGIN
    SELECT trigger_body INTO v_long 
      FROM all_triggers 
     WHERE owner = p_owner AND table_name = p_table;
    v_vc := v_long;
    RETURN v_vc;
END;
SELECT table_owner || '.' || table_name AS table_id, 
       owner || '.' || trigger_name AS trigger_id,
       LOWER(trigger_name)  AS trigger_name,
       get_vc(owner, table_name, trigger_body) AS trigger_body,
       trigger_type,
       triggering_event
  FROM all_triggers
 WHERE table_owner = SUBSTR({1}, 1, INSTR({1}, '.') - 1)
   AND table_name = SUBSTR({1}, INSTR({1}, '.', -1) + 1)