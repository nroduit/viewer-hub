SELECT pg_terminate_backend(pg_stat_activity.pid)
FROM pg_stat_activity
WHERE pg_stat_activity.datname = 'weasisconfig'
  AND pid <> pg_backend_pid();

DROP DATABASE weasisconfig;

CREATE DATABASE weasisconfig WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE = 'en_US.utf8';

ALTER DATABASE weasisconfig OWNER TO weasis;

