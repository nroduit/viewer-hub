-- SELECT override_config with 'WEASIS 3D' group TARGET
select *
from override_config
         inner join package_version p on package_version_id = p.id
         inner join launch_config l on launch_config_id = l.id
         inner join target t on target_id = t.id
where t.name like '%3D';

-- CREATE override_config package='3.8.*', launch_config='default', target_id='WEASIS 3D'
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
          where p.version_number like '3.8.%'
            and l.name like '%3d'
            and t.name = 'WEASIS 3D')
select lc.id, oc.package_version_id, oc.target_id
from lc,
     oc
ON CONFLICT
    DO NOTHING;

-- CREATE override_config package='4.2.*', launch_config='default', target_id='WEASIS 3D'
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
            and l.name like '%3d'
            and t.name = 'WEASIS 3D')
select lc.id, oc.package_version_id, oc.target_id
from lc,
     oc
ON CONFLICT
    DO NOTHING;

------------------------------------------------------------------------------------------------------------------------
-- UPDATE weasis_property to match 'default' LAUNCH_CONFIG with 'WEASIS 3D' group in place of '.. 3d' LAUNCH_CONFIG
------------------------------------------------------------------------------------------------------------------------
-- select *
-- from weasis_property
-- where (override_config_package_version_id, override_config_launch_config_id, override_config_target_id) in
--       (select package_version_id, launch_config_id, target_id
--        from override_config
--                 inner join package_version p on package_version_id = p.id
--                 inner join launch_config l on launch_config_id = l.id
--                 inner join target t on target_id = t.id
--        where p.version_number like '3.8.%'
--          and l.name like '%3d'
--          and t.name = 'WEASIS 3D');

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
       where p.version_number like '3.8.%'
         and l.name like '%3d'
         and t.name = 'WEASIS 3D');

-- select *
-- from weasis_property
-- where (override_config_package_version_id, override_config_launch_config_id, override_config_target_id) in
--       (select package_version_id, launch_config_id, target_id
--        from override_config
--                 inner join package_version p on package_version_id = p.id
--                 inner join launch_config l on launch_config_id = l.id
--                 inner join target t on target_id = t.id
--        where p.version_number like '3.8.%'
--          and l.name like 'default'
--          and t.name like '%3D');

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
       where p.version_number like '3.8.%'
         and l.name like '%3d'
         and t.name like '%3D');

------------------------------------------------------------------------------------------------------------------------
-- IDEM with 4.2.*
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
--          and l.name like '%3d'
--          and t.name = 'WEASIS 3D');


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
         and l.name like '%3d'
         and t.name = 'WEASIS 3D');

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
--          and t.name like '%3D');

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
         and l.name like '%3d'
         and t.name like '%3D');