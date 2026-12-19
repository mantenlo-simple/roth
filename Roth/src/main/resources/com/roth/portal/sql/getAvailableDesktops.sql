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
   (SELECT {1} AS user_id),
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
SELECT desktop_title,
       --CONCAT(desktop_uri, CASE WHEN INSTR(desktop_uri, '?') THEN '&' ELSE '?' END, '_pdtid=', desktop_id) AS desktop_uri,
       (SELECT CASE WHEN INSTR(p.portlet_uri, 'javascript:') THEN p.portlet_uri
                    ELSE CONCAT(p.portlet_uri, CASE WHEN INSTR(p.portlet_uri, '?') THEN '&' ELSE '?' END, '_pdtid=', z.desktop_id) END
		  FROM book b
		  JOIN page pg
		    ON pg.book_id = b.book_id
		  JOIN portlet p
		    ON p.portlet_id = pg.portlet_id
		  JOIN portlet_role pr
		    ON pr.portlet_id = p.portlet_id
		 WHERE b.lineage LIKE CONCAT('% ', z.book_id, ' %')
		   AND EXISTS 
		       (SELECT 1
		          FROM role_set
		         WHERE role_id = pr.role_id) 
		 ORDER BY b.lineage, b.sequence, pg.sequence 
		 LIMIT 1) AS desktop_uri,
       desktop_icon
  FROM desktop z
 WHERE desktop_id != 1
   AND (z.book_id IS NULL
    OR  EXISTS 
        (SELECT p.book_id
           FROM book b
           JOIN page p
             ON p.book_id = b.book_id
           JOIN portlet_role pr
             ON pr.portlet_id = p.portlet_id
          WHERE p.portlet_id > 0
            AND b.lineage LIKE CONCAT('% ', z.book_id, ' %')
            AND EXISTS 
                (SELECT 1
                   FROM role_set
                  WHERE role_id = pr.role_id)))
 ORDER BY desktop_title 