/*
 *  Copyright (c) 2022-2026 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

-- SELECT override_config with '%ANNOTATIONS' group TARGET
select *
from override_config
         inner join package_version p on package_version_id = p.id
         inner join launch_config l on launch_config_id = l.id
         inner join target t on target_id = t.id
-- where l.name like '%annotations';
-- where t.name like 'DROIT EXPORT ANNOTATIONS';
where t.name like '%ANNOTATIONS';

-- CREATE override_config package='4.*', launch_config='default', target_id='DROIT EXPORT ANNOTATIONS'
INSERT INTO override_config (launch_config_id, package_version_id, target_id)
with lc as (select id
            from launch_config
            where name like 'default'),
     oc as
         (select package_version_id, target_id
          from override_config
                   inner join package_version p on package_version_id = p.id
                   inner join launch_config l on launch_config_id = l.id
                   inner join target t on target_id = t.id
          where p.version_number like '4.%'
            and l.name like '%annotations'
            and t.name = 'DROIT EXPORT ANNOTATIONS')
select lc.id, oc.package_version_id, oc.target_id
from lc,
     oc
ON CONFLICT
    DO NOTHING;

------------------------------------------------------------------------------------------------------------------------
-- UPDATE weasis_property to match 'default' LAUNCH_CONFIG with 'DROIT EXPORT ANNOTATIONS' group in place of '.. ANNOTATIONS' LAUNCH_CONFIG
------------------------------------------------------------------------------------------------------------------------

-- select *
-- from weasis_property
-- where (override_config_package_version_id, override_config_launch_config_id, override_config_target_id) in
--       (select package_version_id, launch_config_id, target_id
--        from override_config
--                 inner join package_version p on package_version_id = p.id
--                 inner join launch_config l on launch_config_id = l.id
--                 inner join target t on target_id = t.id
--        where p.version_number like '4.%'
--          and l.name like '%annotations'
--          and t.name = 'DROIT EXPORT ANNOTATIONS');

update weasis_property
set override_config_launch_config_id = (select id
                                        from launch_config
                                        where name like 'default')
where (override_config_package_version_id, override_config_launch_config_id, override_config_target_id) in
      (select package_version_id, launch_config_id, target_id
       from override_config
                inner join package_version p on package_version_id = p.id
                inner join launch_config l on launch_config_id = l.id
                inner join target t on target_id = t.id
       where p.version_number like '4.%'
         and l.name like '%annotations'
         and t.name = 'DROIT EXPORT ANNOTATIONS');

-- select *
-- from weasis_property
-- where (override_config_package_version_id, override_config_launch_config_id, override_config_target_id) in
--       (select package_version_id, launch_config_id, target_id
--        from override_config
--                 inner join package_version p on package_version_id = p.id
--                 inner join launch_config l on launch_config_id = l.id
--                 inner join target t on target_id = t.id
--        where p.version_number like '4.%'
--          and l.name like 'default'
--          and t.name like '%ANNOTATIONS');

------------------------------------------------------------------------------------------------------------------------
--REMOVE unused override_config
------------------------------------------------------------------------------------------------------------------------

delete
-- select *
from override_config
where (package_version_id, launch_config_id, target_id) in
      (select package_version_id, launch_config_id, target_id
       from override_config
                inner join package_version p
                           on package_version_id = p.id
                inner join launch_config l on launch_config_id = l.id
                inner join target t on target_id = t.id
       where p.version_number like '4.%'
         and l.name like '%annotations'
         and t.name like '%ANNOTATIONS');