SELECT pg_terminate_backend(pg_stat_activity.pid)
FROM pg_stat_activity
WHERE pg_stat_activity.datname = 'weasis'
  AND pid <> pg_backend_pid();

DROP DATABASE weasis;

CREATE DATABASE weasis WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE = 'en_US.utf8';

ALTER DATABASE weasis OWNER TO weasis;

