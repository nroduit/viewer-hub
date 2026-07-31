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

-- hibernate sequence
create sequence hibernate_sequence INCREMENT 1;
select setval('hibernate_sequence', nextval('pk_hug_weasis_pref'));

-- groups
ALTER TABLE groups RENAME CONSTRAINT "group_id_fk" TO "groups_group_id_fkey";
ALTER TABLE groups RENAME CONSTRAINT "member_id_fk" TO "groups_member_id_fkey";

CREATE INDEX groups_group_id_index ON groups USING btree(group_id);
CREATE INDEX groups_member_id_index ON groups USING btree(member_id);

-- launch
ALTER TABLE launch RENAME COLUMN launch_prefered_id TO launch_preferred_id;
ALTER TABLE launch RENAME COLUMN value TO selection;
ALTER TABLE launch RENAME CONSTRAINT "launch_config_id_fk" TO "launch_launch_config_id_fkey";
ALTER TABLE launch RENAME CONSTRAINT "launch_prefered_id_fk" TO "launch_launch_preferred_id_fkey";
ALTER TABLE launch RENAME CONSTRAINT "target_id_fk" TO "launch_target_id_fkey";

CREATE INDEX launch_launch_config_id_index ON launch USING btree(launch_config_id);
CREATE INDEX launch_launch_preferred_id_index ON launch USING btree(launch_preferred_id);
CREATE INDEX launch_target_id_index ON launch USING btree(target_id);

-- launch_preferred
ALTER TABLE launch_prefered RENAME TO launch_preferred;
ALTER INDEX launch_prefered_name_uindex RENAME TO launch_preferred_name_uindex;
ALTER INDEX launch_prefered_pkey RENAME TO launch_preferred_pkey;

-- hug_weasis_module => module
ALTER TABLE hug_weasis_module ALTER COLUMN wea_mod_n_id TYPE BIGINT;
ALTER TABLE hug_weasis_module RENAME COLUMN wea_mod_n_id TO id;
ALTER TABLE hug_weasis_module RENAME COLUMN wea_mod_c_name TO name;
ALTER TABLE hug_weasis_module RENAME CONSTRAINT hug_weasis_module_pkey TO module_pkey;
ALTER TABLE hug_weasis_module RENAME TO module;

CREATE UNIQUE INDEX module_name_uindex ON module USING btree(name);

-- hug_weasis_profile => profile
ALTER TABLE hug_weasis_profile ALTER COLUMN wea_profile_n_id TYPE BIGINT ;
ALTER TABLE hug_weasis_profile RENAME COLUMN wea_profile_n_id TO id;
ALTER TABLE hug_weasis_profile RENAME COLUMN wea_profile_c_name TO name;
ALTER TABLE hug_weasis_profile RENAME CONSTRAINT hug_weasis_profile_pkey TO profile_pkey;
ALTER TABLE hug_weasis_profile RENAME TO profile;

CREATE UNIQUE INDEX profile_name_uindex ON profile USING btree(name);

-- hug_weasis_pref => preference
ALTER TABLE hug_weasis_pref ADD target_id BIGINT;
UPDATE hug_weasis_pref pref SET target_id=(SELECT tar.id FROM target tar where tar.name=UPPER(pref.wea_pref_c_user)) where 1=1;

ALTER TABLE hug_weasis_pref RENAME COLUMN wea_pref_n_id TO id;
ALTER TABLE hug_weasis_pref ALTER COLUMN id TYPE BIGINT;
ALTER TABLE hug_weasis_pref RENAME COLUMN wea_pref_n_mod_id TO module_id;
ALTER TABLE hug_weasis_pref ALTER COLUMN module_id TYPE BIGINT;
ALTER TABLE hug_weasis_pref RENAME COLUMN wea_pref_n_profile_id TO profile_id;
ALTER TABLE hug_weasis_pref ALTER COLUMN profile_id TYPE BIGINT;
ALTER TABLE hug_weasis_pref RENAME COLUMN wea_pref_c_content TO content;
ALTER TABLE hug_weasis_pref ALTER COLUMN content TYPE VARCHAR;
ALTER TABLE hug_weasis_pref RENAME COLUMN wea_pref_d_creation_date TO creation_date;
ALTER TABLE hug_weasis_pref RENAME COLUMN wea_pref_d_update_date TO update_date;
ALTER TABLE hug_weasis_pref RENAME TO preference;

ALTER INDEX hug_weasis_pref_pkey RENAME TO preference_pkey;
DROP INDEX idx_pref_user;

INSERT INTO target (name, id, type) SELECT DISTINCT(UPPER(wea_pref_c_user)), NEXTVAL('hibernate_sequence') , 'USER'  FROM preference WHERE target_id IS NULL AND UPPER(wea_pref_C_USER) NOT LIKE 'HOST_%' ON CONFLICT DO NOTHING;
INSERT INTO target (name, id, type) SELECT DISTINCT(TRIM(LEADING 'HOST_' FROM UPPER(wea_pref_c_user))), NEXTVAL('hibernate_sequence'), 'HOST' FROM preference WHERE target_id IS NULL AND UPPER(wea_pref_C_USER) LIKE 'HOST_%' ON CONFLICT DO NOTHING;
UPDATE preference pref SET target_id=(SELECT tar.id FROM target tar WHERE tar.name=TRIM(LEADING 'HOST_'FROM UPPER(pref.wea_pref_c_user))) where target_id IS NULL AND UPPER(wea_pref_C_USER) LIKE 'HOST_%';
UPDATE preference pref SET target_id=(SELECT tar.id FROM target tar WHERE tar.name=UPPER(pref.wea_pref_c_user)) where target_id IS NULL AND UPPER(wea_pref_C_USER) NOT LIKE 'HOST_%';

ALTER TABLE preference DROP COLUMN wea_pref_c_user;

-- DELETE all duplicated prefs
DELETE FROM PREFERENCE PREF WHERE ID IN (SELECT pref.id FROM PREFERENCE PREF INNER JOIN (SELECT id, RANK() OVER (PARTITION BY target_id,profile_id,module_id ORDER BY target_id, profile_id,module_id,update_date DESC NULLS LAST, id DESC) rank FROM PREFERENCE) PREF_RANK ON PREF.ID = PREF_RANK.ID WHERE rank > 1);

CREATE INDEX preference_target_id_index ON preference USING btree(target_id);
CREATE INDEX preference_module_id_index ON preference USING btree(module_id);
CREATE INDEX preference_profile_id_index ON preference USING btree(profile_id);

CREATE UNIQUE INDEX preference_uindex ON preference (target_id, profile_id, module_id);

ALTER TABLE preference ADD CONSTRAINT preference_module_id_fkey FOREIGN KEY (module_id) REFERENCES module(id);
ALTER TABLE preference ADD CONSTRAINT preference_profile_id_fkey FOREIGN KEY (profile_id) REFERENCES profile(id);
ALTER TABLE preference ADD CONSTRAINT preference_target_id_fkey FOREIGN KEY (target_id) REFERENCES target(id);

-- target
ALTER INDEX upper_target_idx RENAME TO target_upper_name_index;

-- drop unused sequence
DROP SEQUENCE pk_hug_weasis_module;
DROP SEQUENCE pk_hug_weasis_pref;
DROP SEQUENCE pk_hug_weasis_profile;
DROP SEQUENCE seq_launch_config;
DROP SEQUENCE seq_launch_prefered;
DROP SEQUENCE seq_target;