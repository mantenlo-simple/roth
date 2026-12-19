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
SELECT g.group_id,
       gr.group_role_id,
       g.group_name,
       g.parent_group_id,
       g.lineage,
       gr.role_id,
       r.role_name,
       gr.created_by,
       gr.created_dts
  FROM `group` g 
  LEFT JOIN (group_role gr
  JOIN role r
    ON r.role_id = gr.role_id
   AND r.role_id = {2})
    ON g.group_id = gr.group_id
 ORDER BY get_group_sort(g.group_id)