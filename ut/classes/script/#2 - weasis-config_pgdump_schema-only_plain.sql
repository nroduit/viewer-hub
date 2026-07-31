-- Inital create weasis DB <=> last weasisConfig structure

-- FULL PSQL import script
--
-- PostgreSQL database dump
--

-- Dumped from database version 13.11
-- Dumped by pg_dump version 15.1

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: weasis
--

-- *not* creating schema, since initdb creates it


ALTER SCHEMA public OWNER TO weasis;

--
-- Name: pg_stat_statements; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pg_stat_statements WITH SCHEMA public;


--
-- Name: EXTENSION pg_stat_statements; Type: COMMENT; Schema: -; Owner: 
--

COMMENT ON EXTENSION pg_stat_statements IS 'track planning and execution statistics of all SQL statements executed';


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: groups; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.groups (
    group_id bigint NOT NULL,
    member_id bigint NOT NULL
);


ALTER TABLE public.groups OWNER TO weasis;

--
-- Name: hug_weasis_module; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.hug_weasis_module (
    wea_mod_n_id integer NOT NULL,
    wea_mod_c_name character varying(100) NOT NULL
);


ALTER TABLE public.hug_weasis_module OWNER TO weasis;

--
-- Name: hug_weasis_pref; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.hug_weasis_pref (
    wea_pref_n_id double precision NOT NULL,
    wea_pref_c_user character varying(40) NOT NULL,
    wea_pref_n_mod_id integer NOT NULL,
    wea_pref_c_content text,
    wea_pref_n_profile_id integer DEFAULT 1 NOT NULL,
    wea_pref_d_creation_date timestamp without time zone,
    wea_pref_d_update_date timestamp without time zone
);


ALTER TABLE public.hug_weasis_pref OWNER TO weasis;

--
-- Name: hug_weasis_profile; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.hug_weasis_profile (
    wea_profile_n_id integer NOT NULL,
    wea_profile_c_name character varying(100)
);


ALTER TABLE public.hug_weasis_profile OWNER TO weasis;

--
-- Name: launch; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.launch (
    target_id bigint NOT NULL,
    launch_config_id bigint NOT NULL,
    launch_prefered_id bigint NOT NULL,
    value character varying(600) NOT NULL
);


ALTER TABLE public.launch OWNER TO weasis;

--
-- Name: launch_config; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.launch_config (
    id bigint NOT NULL,
    name character varying(100) NOT NULL
);


ALTER TABLE public.launch_config OWNER TO weasis;

--
-- Name: launch_prefered; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.launch_prefered (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    type character varying(100) NOT NULL
);


ALTER TABLE public.launch_prefered OWNER TO weasis;

--
-- Name: pk_hug_weasis_module; Type: SEQUENCE; Schema: public; Owner: weasis
--

CREATE SEQUENCE public.pk_hug_weasis_module
    START WITH 284
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20;


ALTER TABLE public.pk_hug_weasis_module OWNER TO weasis;

--
-- Name: pk_hug_weasis_pref; Type: SEQUENCE; Schema: public; Owner: weasis
--

CREATE SEQUENCE public.pk_hug_weasis_pref
    START WITH 199848
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20;


ALTER TABLE public.pk_hug_weasis_pref OWNER TO weasis;

--
-- Name: pk_hug_weasis_profile; Type: SEQUENCE; Schema: public; Owner: weasis
--

CREATE SEQUENCE public.pk_hug_weasis_profile
    START WITH 201
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20;


ALTER TABLE public.pk_hug_weasis_profile OWNER TO weasis;

--
-- Name: seq_launch_config; Type: SEQUENCE; Schema: public; Owner: weasis
--

CREATE SEQUENCE public.seq_launch_config
    START WITH 81
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20;


ALTER TABLE public.seq_launch_config OWNER TO weasis;

--
-- Name: seq_launch_prefered; Type: SEQUENCE; Schema: public; Owner: weasis
--

CREATE SEQUENCE public.seq_launch_prefered
    START WITH 121
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20;


ALTER TABLE public.seq_launch_prefered OWNER TO weasis;

--
-- Name: seq_target; Type: SEQUENCE; Schema: public; Owner: weasis
--

CREATE SEQUENCE public.seq_target
    START WITH 2103
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20;


ALTER TABLE public.seq_target OWNER TO weasis;

--
-- Name: target; Type: TABLE; Schema: public; Owner: weasis
--

CREATE TABLE public.target (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    type character varying(100) NOT NULL
);


ALTER TABLE public.target OWNER TO weasis;

--
-- Name: groups groups_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.groups
    ADD CONSTRAINT groups_pkey PRIMARY KEY (group_id, member_id);


--
-- Name: hug_weasis_module hug_weasis_module_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.hug_weasis_module
    ADD CONSTRAINT hug_weasis_module_pkey PRIMARY KEY (wea_mod_n_id);


--
-- Name: hug_weasis_pref hug_weasis_pref_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.hug_weasis_pref
    ADD CONSTRAINT hug_weasis_pref_pkey PRIMARY KEY (wea_pref_n_id);


--
-- Name: hug_weasis_profile hug_weasis_profile_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.hug_weasis_profile
    ADD CONSTRAINT hug_weasis_profile_pkey PRIMARY KEY (wea_profile_n_id);


--
-- Name: launch_config launch_config_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.launch_config
    ADD CONSTRAINT launch_config_pkey PRIMARY KEY (id);


--
-- Name: launch launch_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.launch
    ADD CONSTRAINT launch_pkey PRIMARY KEY (target_id, launch_config_id, launch_prefered_id);


--
-- Name: launch_prefered launch_prefered_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.launch_prefered
    ADD CONSTRAINT launch_prefered_pkey PRIMARY KEY (id);


--
-- Name: target target_pkey; Type: CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.target
    ADD CONSTRAINT target_pkey PRIMARY KEY (id);


--
-- Name: idx_pref_user; Type: INDEX; Schema: public; Owner: weasis
--

CREATE INDEX idx_pref_user ON public.hug_weasis_pref USING btree (wea_pref_c_user);


--
-- Name: launch_config_name_uindex; Type: INDEX; Schema: public; Owner: weasis
--

CREATE UNIQUE INDEX launch_config_name_uindex ON public.launch_config USING btree (name);


--
-- Name: launch_prefered_name_uindex; Type: INDEX; Schema: public; Owner: weasis
--

CREATE UNIQUE INDEX launch_prefered_name_uindex ON public.launch_prefered USING btree (name);


--
-- Name: target_name_uindex; Type: INDEX; Schema: public; Owner: weasis
--

CREATE UNIQUE INDEX target_name_uindex ON public.target USING btree (name);


--
-- Name: upper_target_idx; Type: INDEX; Schema: public; Owner: weasis
--

CREATE INDEX upper_target_idx ON public.target USING btree (upper((name)::text));


--
-- Name: groups group_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.groups
    ADD CONSTRAINT group_id_fk FOREIGN KEY (group_id) REFERENCES public.target(id);


--
-- Name: launch launch_config_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.launch
    ADD CONSTRAINT launch_config_id_fk FOREIGN KEY (launch_config_id) REFERENCES public.launch_config(id);


--
-- Name: launch launch_prefered_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.launch
    ADD CONSTRAINT launch_prefered_id_fk FOREIGN KEY (launch_prefered_id) REFERENCES public.launch_prefered(id);


--
-- Name: groups member_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.groups
    ADD CONSTRAINT member_id_fk FOREIGN KEY (member_id) REFERENCES public.target(id);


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


--
-- Name: launch target_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: weasis
--

ALTER TABLE ONLY public.launch
    ADD CONSTRAINT target_id_fk FOREIGN KEY (target_id) REFERENCES public.target(id);


--
-- Name: SCHEMA public; Type: ACL; Schema: -; Owner: weasis
--

REVOKE USAGE ON SCHEMA public FROM PUBLIC;
GRANT ALL ON SCHEMA public TO PUBLIC;


--
-- PostgreSQL database dump complete
--

