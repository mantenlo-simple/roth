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
SELECT r.role_name 
  FROM user_role ur
  JOIN role r
    ON r.role_id = ur.role_id
 WHERE ur.user_id = {1}
UNION     
SELECT r.role_name
  FROM role r
  JOIN group_role gr
    ON gr.role_id = r.role_id
 WHERE EXISTS 
       (SELECT 1
		  FROM user_group ug
          JOIN `group` g
			ON g.group_id = ug.group_id
		 WHERE ug.user_id = {1}
		   AND g.lineage LIKE CONCAT('% ', gr.group_id, ' %'))