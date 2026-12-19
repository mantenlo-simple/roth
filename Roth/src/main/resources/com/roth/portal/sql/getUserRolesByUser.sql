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
SELECT ur.user_role_id,
       ur.user_id,
       r.role_id,
       r.role_name,
       ur.created_by,
       ur.created_dts
  FROM role r 
  LEFT JOIN user_role ur
    ON r.role_id = ur.role_id
   AND ur.user_id = {1}
 WHERE r.role_name NOT IN ('Anonymous', 'Authenticated')
       {sql: 3}
 ORDER BY r.role_name