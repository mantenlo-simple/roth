/*
Copyright 2010 James M. Payne

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
 */
WITH param AS
   (SELECT {1} AS book_id,
           {2} AS user_id),
	 role_set AS
   (SELECT role_id
	  FROM user_role ur
      JOIN param
	    ON ur.user_id = param.user_id
	UNION
	SELECT role_id
	  FROM role
     CROSS JOIN param
	 WHERE param.user_id IS NOT NULL
	   AND role_name = 'Authenticated'
	UNION
	SELECT role_id
	  FROM role
	 CROSS JOIN param
	 WHERE param.user_id IS NULL
	   AND role_name = 'Anonymous'
	 UNION
	SELECT DISTINCT role_id
	  FROM group_role gr
     CROSS JOIN param
	 WHERE EXISTS 
		   (SELECT g.lineage
			  FROM `group` g
			  JOIN user_group ug
				ON ug.group_id = g.group_id
			 WHERE INSTR(g.lineage, CONCAT(' ', gr.group_id, ' ')) > 0
			   AND ug.user_id = param.user_id))    
SELECT 'BOOK' AS item_type, 
       z.book_id,
       book_title AS title,
       NULL AS portlet_uri,
       sequence
  FROM book z
  JOIN param
    ON z.parent_book_id = param.book_id
 WHERE EXISTS
       (SELECT 1
          FROM role_set rs
          JOIN portlet_role pr
            ON rs.role_id = pr.role_id
		  JOIN page p
            ON p.portlet_id = pr.portlet_id
		 WHERE p.book_id = z.book_id)
 UNION ALL
SELECT 'PAGE' AS item_type,
       NULL AS book_id,
       p.page_title AS title,
       t.portlet_uri,
       sequence
  FROM param
  JOIN page p
    ON p.book_id = param.book_id
  JOIN portlet t
    ON t.portlet_id = p.portlet_id
 WHERE EXISTS
       (SELECT 1
          FROM role_set rs
          JOIN portlet_role pr
            ON rs.role_id = pr.role_id
         WHERE pr.portlet_id = t.portlet_id)
 ORDER BY sequence