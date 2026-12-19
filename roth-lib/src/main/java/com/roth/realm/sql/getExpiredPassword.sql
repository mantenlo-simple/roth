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
SELECT u.password
  FROM user u
  JOIN domain d
    ON d.domain_id = u.domain_id
 WHERE (u.alias = {2}
    OR  (d.domain_name = {1}
   AND   u.username = {2}))
   AND LENGTH(u.password) IN (40, 64, 128, 256)
   AND DATEDIFF(IFNULL(u.expire_dts, DATE_ADD(SYSDATE(), INTERVAL 1 DAY)), SYSDATE()) >= -d.pwd_max_expired_age