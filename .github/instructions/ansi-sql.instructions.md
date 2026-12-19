---
applyTo: "**/*.sql"
---
# Cross-Dialect ANSI SQL Formatting Rules (Strict Central Column Layout)

Format all SQL code according to the core ANSI standard while accommodating cross-platform support for Oracle, MySQL, T-SQL, and PostgreSQL using a strict central-axis alignment.

## 1. Central Axis Layout & Indentation
- **Central Column Alignment**: Format the code around an imaginary 1-character-wide vertical line. 
- **Left-Side Keywords & Operators**: Only the first keyword of a primary clause (`SELECT`, `FROM`, `WHERE`, `JOIN`, `GROUP`, `ORDER`), primary modifiers (`LEFT`, `RIGHT`, `CROSS`), and logical conditional operators (`AND`, `OR`) must sit to the left of the central axis, right-aligned against it.
- **Right-Side Secondary Keywords**: Subsequent keywords belonging to the same clause (like `BY` in `GROUP BY`, or `JOIN` in `LEFT JOIN`) must sit to the right of the central axis line.
- **Left-Align Content**: All field names, tables, and conditional expressions must sit to the right of the central axis, left-aligned with each other.

## 2. Structural Line Rules
- **No Line Breaks After SELECT**: Do not enter a carriage return or line break immediately after the `SELECT` keyword. The first column or field must sit on the exact same line as `SELECT`.
- **Trailing Commas**: Place commas separating field names at the absolute end of lines.

## 3. Parenthetical Expressions & Order of Operations
- **Left-Side Operator Retention**: Even inside complex nested logic, the conditional operators (`AND`, `OR`) must remain strictly on the left side of the central axis line.
- **Parentheses Placement**: Opening parentheses `(` appear on the right side of the axis line. 
- **Nesting Alignment**: Align expressions on subsequent lines to match the character position immediately following the opening parenthesis `(` of that specific nesting level. Do not add arbitrary padding spaces.

## 4. Join Explicitly & Implicitly Rules
- **Omit Redundant Join Modifiers**: Omit the explicit `INNER` and `OUTER` keywords entirely. 
- **Standard Joins**: Use a bare `JOIN` instead of `INNER JOIN`.
- **Outer/Cross Joins**: Use `LEFT JOIN`, `RIGHT JOIN`, or `CROSS JOIN` instead of writing out `LEFT OUTER JOIN`, `RIGHT OUTER JOIN`, etc. The keywords `LEFT`, `RIGHT`, and `CROSS` perfectly imply the outer or cross-nature of the join.

## 5. Subquery Formatting Rules
- **Line Break After Operator**: When using comparison operators (`=`, `<>`, `!=`) or logical membership operators (`IN`, `EXISTS`, `NOT IN`, `NOT EXISTS`) to initiate a subquery, enter a carriage return immediately after the operator.
- **Immediate Open Parenthesis**: Place the opening parenthesis `(` on the new line to the right of the central axis. 
- **No Carriage Return After Open Parenthesis**: Do not enter a carriage return after the opening parenthesis. The inner subquery's `SELECT` statement must follow immediately on that same line.
- **Inline Close Parenthesis**: Do not enter a carriage return before the closing parenthesis. Append the closing parenthesis `)` directly to the end of the last line of the subquery.

## 6. Aliasing Rules
- **SELECT Clause Aliases**: Always use the explicit `AS` keyword when renaming expressions or columns in the `SELECT` clause (e.g., `COUNT(*) AS total`).
- **FROM/JOIN Clause Aliases**: Do not use the `AS` keyword when aliasing tables or views in `FROM` or `JOIN` clauses. Simply separate the table name and alias with a space (e.g., `FROM users u`).

## 7. Conflict Resolution Rules
To ensure code runs reliably across Oracle, MySQL, T-SQL, and PostgreSQL, strictly apply these syntactic compromises:
- **String Concatenation**: Avoid vendor symbols (`+` or `||`). Always use the ANSI-compliant `CONCAT(str1, str2)` function.
- **Identifiers**: Do not use backticks (\``) or square brackets (`[`). Use bare unquoted lowercase identifiers unless spaces force standard ANSI double-quotes (`"identifier"`).
- **Boolean Literals**: Prefer standard integer values `1` and `0` instead of `TRUE`/`FALSE` keywords to ensure full cross-dialect type safety.

## Visual Formatting Reference

The vertical line (`|`) represents the 1-character-wide central column axis. Note how the operators stay left of the line, while expressions match the exact alignment of their grouping level.

    SELECT | u.user_id,
           | CONCAT(u.first_name, u.last_name) AS full_name
      FROM | users u
      LEFT | JOIN order_summary o
        ON | u.user_id = o.user_id
     WHERE | u.is_active = 1
       AND | (b = c
        OR |  c = d
        OR |  (d IN (x, y, z)
       AND |   e = f))
     GROUP | BY u.user_id,
           | u.first_name;
