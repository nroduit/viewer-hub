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

-- SELECT override_config with '%3D%' group TARGET
select *
from override_config
         inner join package_version p on package_version_id = p.id
         inner join launch_config l on launch_config_id = l.id
         inner join target t on target_id = t.id
where t.name like '%3D%';

-- CREATE override_config launch_config='default', target_id like '%3D%'

-- This request 'reapplies' certain mappings to the default configuration based on mappings that are already
-- present in other configurations that are targeted by the '%3d' filter.

INSERT INTO override_config (launch_config_id, package_version_id, target_id)
WITH default_lc AS (SELECT id
                    FROM launch_config
                    WHERE name = 'default'),
     source_pairs AS (SELECT DISTINCT oc.package_version_id,
                                      oc.target_id
                      FROM override_config oc
                               JOIN launch_config lc ON lc.id = oc.launch_config_id
                               JOIN target t ON t.id = oc.target_id
                      WHERE lc.name LIKE '%3d'
                        AND t.name LIKE '%3D%')
SELECT default_lc.id,
       source_pairs.package_version_id,
       source_pairs.target_id
FROM default_lc
         CROSS JOIN source_pairs
ON CONFLICT DO NOTHING;

-- default_lc retrieves the ID of the default configuration.
-- source_pairs retrieves the (package_version_id, target_id) pairs already used in configurations whose names end with 3d, with targets whose names contain 3D.
-- The CROSS JOIN combines the default configuration with all these pairs.
-- ON CONFLICT DO NOTHING prevents duplicates if certain rows already exist.

------------------------------------------------------------------------------------------------------------------------
-- UPDATE weasis_property to match 'default' LAUNCH_CONFIG with '.. 3D' group in place of '.. 3d' LAUNCH_CONFIG
------------------------------------------------------------------------------------------------------------------------
select *
from weasis_property
where (override_config_package_version_id, override_config_launch_config_id, override_config_target_id) in
      (select package_version_id, launch_config_id, target_id
       from override_config
                inner join package_version p on package_version_id = p.id
                inner join launch_config l on launch_config_id = l.id
                inner join target t on target_id = t.id
       where l.name like '%3d'
         and t.name like '%3D%');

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
       where l.name like '%3d'
         and t.name like '%3D%');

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
       where l.name like '%3d'
         and t.name like '%3D%');
