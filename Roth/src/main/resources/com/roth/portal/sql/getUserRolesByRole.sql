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
       u.user_id,
       u.username,
       u.domain_id,
       r.role_id,
       r.role_name,
       r.created_by,
       r.created_dts
  FROM user u 
  LEFT JOIN (user_role ur
  JOIN role r
    ON r.role_id = ur.role_id
   AND r.role_id = {2})
    ON ur.user_id = u.user_id
 WHERE u.username != 'anonymous'
 ORDER BY u.username