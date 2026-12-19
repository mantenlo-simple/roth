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
   (SELECT {1} AS user_id)
SELECT desktop_id,
       desktop_name,
       desktop_title,
       book_id,
       theme_id
  FROM desktop z
  JOIN param
 WHERE EXISTS 
       (SELECT p.book_id
          FROM book b,
               page p,
               portlet_role pr
         WHERE b.book_id = p.book_id
           AND p.portlet_id = pr.portlet_id
           AND b.lineage LIKE CONCAT('% ', z.book_id, ' %')
           AND pr.role_id IN 
               (SELECT ur.role_id
				  FROM param
				  JOIN user_role ur
					ON ur.user_id = param.user_id
				SELECT role_id
                  FROM role
				 WHERE param.user_id IS NOT NULL
                   AND role_name = 'Authenticated'
			    UNION
                SELECT role_id
                  FROM role
				 WHERE param.user_id IS NULL
                   AND role_name = 'Anonymous'
				UNION     
				SELECT gr.role_id
				  FROM group_role gr
				 WHERE EXISTS 
					   (SELECT 1
						  FROM param
						  JOIN user_group ug
							ON ug.user_id = param.user_id
						  JOIN `group` g
							ON g.group_id = ug.group_id
						 WHERE g.lineage LIKE CONCAT('% ', gr.group_id, ' %'))))