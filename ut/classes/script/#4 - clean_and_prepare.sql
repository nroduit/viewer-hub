------------------------------------------------------------------------------------------------------------------------
-- CLEANING
------------------------------------------------------------------------------------------------------------------------
-- LIST undesired LAUNCH_CONFIG
select *
from launch_config
where name not in
      ('default', 'dicomizer', '3d', 'animati-3d', 'clipboard_form', 'ko-builder', 'citrix', 'non-dicom-explorer');

-- LIST unused LAUNCH according to undesired LAUNCH_CONFIG
select *
from launch
         inner join target as t ON target_id = t.id
         inner join launch_config as l ON launch_config_id = l.id
         inner join launch_preferred p on launch_preferred_id = p.id
where launch_config_id in (select id
                           from launch_config
                           where name not in ('default', 'dicomizer', '3d', 'animati-3d',
                                              'clipboard_form', 'ko-builder', 'citrix',
                                              'non-dicom-explorer'));

-- REMOVE unused LAUNCH according to undesired LAUNCH_CONFIG
delete
-- select *
from launch
where launch_config_id in (select id
                           from launch_config
                           where name not in ('default', 'dicomizer', '3d', 'animati-3d',
                                              'clipboard_form', 'ko-builder', 'citrix',
                                              'non-dicom-explorer'));

-- REMOVE unused LAUNCH_PREFERRED according to undesired LAUNCH_CONFIG
delete
-- select *
from launch_preferred
where id in (select launch_preferred_id
             from launch
             where launch_config_id in (select id
                                        from public.launch_config
                                        where name not in ('default', 'dicomizer', '3d', 'animati-3d', 'clipboard_form',
                                                           'ko-builder', 'citrix', 'non-dicom-explorer')));

-- REMOVE undesired LAUNCH_CONFIG
DELETE
-- select *
from launch_config
where name not in
      ('default', 'dicomizer', '3d', 'animati-3d', 'clipboard_form', 'ko-builder', 'citrix', 'non-dicom-explorer');

-- delete
select *
from launch_config
where id not in (select launch_config_id from launch);

------------------------------------------------------------------------------------------------------------------------
-- LIST distinct GROUPS (those already linked with TARGET)
select distinct group_id, t.name, t.type
from groups
         inner join target t on group_id = t.id
order by group_id;

-- LIST undesired GROUPS
select distinct group_id, t.name, t.type
from groups
         inner join target t on group_id = t.id
where group_id not in (select id
                       from target
                       where name in
                             ('DEFAULT', 'VM CITRIX', 'WEASIS 3D', 'DROIT EXPORT'));

-- LIST undesired TARGET GROUP
select *
from target
where name not in
      ('DEFAULT', 'VM CITRIX', 'WEASIS 3D', 'DROIT EXPORT')
  AND type like '%GROUP'
--   AND    name like '%WEASIS%';
order by id;

-- LIST unused LAUNCH according to undesired TARGET GROUP
select *
from launch
         inner join target as t ON target_id = t.id
         inner join launch_config as l ON launch_config_id = l.id
         inner join launch_preferred p on launch_preferred_id = p.id
where target_id in (select id
                    from target
                    where name not in
                          ('DEFAULT', 'VM CITRIX', 'WEASIS 3D', 'DROIT EXPORT'));

-- REMOVE unused LAUNCH according to undesired TARGET GROUP
delete
-- select *
from launch
where target_id in (select id
                    from target
                    where name not in
                          ('DEFAULT', 'VM CITRIX', 'WEASIS 3D', 'DROIT EXPORT'));

-- REMOVE unused LAUNCH_PREFERRED according to undesired TARGET GROUP
delete
-- select *
from launch_preferred
where id in (select launch_preferred_id
             from launch
             where target_id in (select id
                                 from target
                                 where name not in
                                       ('DEFAULT', 'VM CITRIX', 'WEASIS 3D', 'DROIT EXPORT')));
-- REMOVE undesired GROUPS
delete
from groups
where group_id not in (select id
                       from target
                       where name in
                             ('DEFAULT', 'VM CITRIX', 'WEASIS 3D', 'DROIT EXPORT'));

-- REMOVE unused TARGET GROUP either in LAUNCH and OVERRIDE_CONFIG (double check !!)
delete
-- select *
from target
where id not in (select target_id from launch)
  and id not in (select target_id from override_config)
  and type like '%GROUP';

------------------------------------------------------------------------------------------------------------------------
-- LIST distinct PROFILE (already linked with a PREFERENCE)
select distinct profile_id, p.name
from preference
         inner join profile p on profile_id = p.id
order by profile_id;

-- LIST undesired PROFILE
select *
from profile
where name not in ('default', 'dicomizer', 'clipboard_form', 'ko-builder');

-- LIST unused PREFERENCE according to undesired PROFILE
select *
from preference
         inner join profile p on profile_id = p.id
         inner join module as m ON module_id = m.id
         inner join target as t ON target_id = t.id
where profile_id in (select id from profile where name not in ('default', 'dicomizer', 'clipboard_form', 'ko-builder'))

-- REMOVE unused PREFERENCE according to undesired PROFILE
delete
-- select *
from preference
where profile_id in (select id from profile where name not in ('default', 'dicomizer', 'clipboard_form', 'ko-builder'))

-- REMOVE unused PROFILE in preference (double check !!)
delete
-- select *
from profile
where id not in (select distinct profile_id from preference);

-- REMOVE undesired profile
delete
from profile
where name not in ('default', 'dicomizer', 'clipboard_form', 'ko-builder');

------------------------------------------------------------------------------------------------------------------------
-- ADD MISSING
------------------------------------------------------------------------------------------------------------------------
-- LAUNCH_CONFIG

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), 'default')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), 'dicomizer')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), '3d')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), 'animati-3d')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), 'clipboard_form')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), 'ko-builder')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
VALUES (NEXTVAL('hibernate_sequence'), 'citrix')
ON CONFLICT DO NOTHING;

INSERT INTO launch_config (id, name)
SELECT NEXTVAL('hibernate_sequence'), 'non-dicom-explorer'
ON CONFLICT DO NOTHING;

------------------------------------------------------------------------------------------------------------------------
-- TARGET
-- select * from target where type like '%GROUP';

INSERT INTO target (id, name, type)
SELECT NEXTVAL('hibernate_sequence'), 'VM CITRIX', 'HOSTGROUP'
ON CONFLICT DO NOTHING;

INSERT INTO target (id, name, type)
SELECT NEXTVAL('hibernate_sequence'), 'WEASIS 3D', 'HOSTGROUP'
ON CONFLICT DO NOTHING;

INSERT INTO target (id, name, type)
SELECT NEXTVAL('hibernate_sequence'), 'DROIT EXPORT', 'USERGROUP'
ON CONFLICT DO NOTHING;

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

------------------------------------------------------------------------------------------------------------------------
-- PROFILE
-- select * from profile;

INSERT INTO profile (id, name)
SELECT NEXTVAL('hibernate_sequence'), 'dicomizer'
ON CONFLICT DO NOTHING;

INSERT INTO profile (id, name)
SELECT NEXTVAL('hibernate_sequence'), 'clipboard_form'
ON CONFLICT DO NOTHING;

INSERT INTO profile (id, name)
SELECT NEXTVAL('hibernate_sequence'), 'ko-builder'
ON CONFLICT DO NOTHING;

