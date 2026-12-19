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
SELECT p.portlet_role_id,
       p.portlet_id,
       r.role_name,
       r.role_id,
       p.created_by,
       p.created_dts
  FROM role r 
  LEFT JOIN portlet_role p
    ON r.role_id = p.role_id
   AND p.portlet_id = {2}
 ORDER BY r.role_name