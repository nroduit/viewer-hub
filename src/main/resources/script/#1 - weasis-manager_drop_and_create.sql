SELECT pg_terminate_backend(pg_stat_activity.pid)
FROM pg_stat_activity
WHERE pg_stat_activity.datname = 'viewer-hub'
  AND pid <> pg_backend_pid();

DROP DATABASE "viewer-hub";

CREATE DATABASE "viewer-hub" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE = 'en_US.utf8';

ALTER DATABASE "viewer-hub" OWNER TO "viewer-hub";

