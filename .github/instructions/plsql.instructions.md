---
applyTo: "**/*.{pks,pkb,plsql,prc,fnc,trg}"
---
# PL/SQL Formatting and Style Rules (Hybrid Procedural / SQL Layout)

Format all PL/SQL files using left-justified procedural logic combined with a strict central-axis layout for any embedded SQL blocks.

## 1. Procedural PL/SQL Formatting (Non-SQL Code)
- **Left-Justification**: Structure all non-SQL block wrappers (`PROCEDURE`, `FUNCTION`, `RETURN`, `IS`, `BEGIN`, `IF`, `ELSE`, `EXCEPTION`, `END`) flush to the left margin.
- **Function Returns**: Place the structural `RETURN <type> IS` signature statement cleanly against the left margin, on its own line below the parameter block.
- **Block Indentation**: Use 4 spaces per indent level for nested execution logic statements (including internal operational `RETURN` values) inside blocks or sub-elements. Do not use tab characters.
- **Parameter List Parentheses**: The opening parenthesis `(` for a routine parameter list must be indented exactly 3 spaces. This ensures that the parameters inside the block line up perfectly at the standard 4-space positioning line.
- **Inline Controls**: Place the `THEN` keyword on the exact same line as its matching `IF` statement.

## 2. Embedded SQL Central Axis Layout & Indentation
Apply these specific rules exclusively to DML statements (`SELECT`, `INTO`, `FROM`, `WHERE`, `JOIN`, `GROUP`, `ORDER`) nested within PL/SQL code:
- **Central Column Alignment**: Format the SQL statement around an imaginary 1-character-wide vertical line.
- **Left-Side Keywords & Operators**: Only the first keyword of an SQL clause, primary modifiers (`LEFT`, `RIGHT`), and logical conditional operators (`AND`, `OR`) sit to the left of the central axis, right-aligned against it.
- **Right-Side Secondary Keywords**: Subsequent keywords belonging to the same clause (like `BY` in `GROUP BY`, or `JOIN` in `LEFT JOIN`) sit to the right of the central axis line.
- **Left-Align Content**: All field names, table names, variables, and expressions sit to the right of the central axis, left-aligned with each other.

## 3. Structural Line & Parenthetical Rules (Within SQL)
- **No Line Breaks After SELECT**: Do not enter a carriage return immediately after the `SELECT` keyword.
- **Trailing Commas**: Place commas separating field names at the absolute end of lines.
- **Nesting Alignment**: Align nested conditional expressions to match the character position immediately following the opening parenthesis `(` of that specific nesting level.
- **Subqueries**: Drop carriage returns after open parentheses or before closing parentheses inside inline query conditions.

## 4. Naming Conventions & Type Case
- **Keywords**: All SQL and PL/SQL keywords/built-in types must be UPPERCASE.
- **Identifiers**: Write variable names, tables, and column names in lowercase.
- **Prefixes**: Use `p_` for parameters (e.g., `p_user_id`), `l_` for local variables (e.g., `l_status_code`), and `c_` for constants.

## Visual Formatting Reference

The vertical line (`|`) represents the 1-character-wide central column axis used **only** during the SQL statement phase. Note the left-justified position of `RETURN NUMBER IS`.

FUNCTION get_user_status
   (p_user_id IN users.user_id%TYPE,
    p_is_active OUT BOOLEAN)
RETURN NUMBER IS
    l_status_code VARCHAR2(10);
BEGIN
    SELECT | u.status 
      INTO | v_status_code
      FROM | users u
      LEFT | JOIN account_details a
        ON | u.user_id = a.user_id
     WHERE | u.user_id = p_user_id
       AND | (b = c
        OR |  c = d
        OR |  (d IN (x, y, z)
       AND |   e = f));

    IF v_status_code = 'ACTIVE' THEN
        p_is_active := TRUE;
    ELSE
        p_is_active := FALSE;
    END IF;

    RETURN 1;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        p_is_active := FALSE;
    RETURN 0;
END get_user_status;
