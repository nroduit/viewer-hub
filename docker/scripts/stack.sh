#!/bin/bash
#
#  Copyright (c) 2022-2026 Weasis Team and other contributors.
#
#  This program and the accompanying materials are made available under the terms of the Eclipse
#  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
#  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
#
#  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
#
#
# Manages the local development stack of ViewerHub (everything except ViewerHub itself).

set -euo pipefail

DOCKER_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROJECT=imaging_hub
COMPOSE=(docker compose -p "$PROJECT" --project-directory "$DOCKER_DIR"
  -f "$DOCKER_DIR/docker-compose.yml" -f "$DOCKER_DIR/docker-compose.local.yml")
# Volumes of earlier versions of the stack that no compose file declares anymore
LEGACY_VOLUMES=(local_viewer_hub_minio local_weasis_manager_minio)
# dcm4chee deploys and migrates for a few minutes on the first start
WAIT_TIMEOUT=900

usage() {
  cat <<EOF
Usage: $(basename "$0") <command>

Commands:
  start         Start the stack and wait until every service is healthy
  stop          Stop and remove the containers; the data is kept
  reset [-y]    Remove the containers and ALL the data (volumes and $(dcm4chee_dir_hint))
  status        Show the state of the containers
  logs [svc]    Follow the logs of all services or of one service
  info          Show the URLs and the logins of the stack

The settings and logins come from docker/.env, created from docker/.env.example on the first start.
EOF
}

dcm4chee_dir_hint() {
  echo "${DCM4CHEE_DATA_DIR:-the dcm4chee data folder}"
}

ensure_env() {
  if [[ ! -f "$DOCKER_DIR/.env" ]]; then
    cp "$DOCKER_DIR/.env.example" "$DOCKER_DIR/.env"
    echo "Created docker/.env from docker/.env.example"
  fi
  set -a
  # shellcheck source=/dev/null
  source "$DOCKER_DIR/.env"
  set +a
}

start() {
  "${COMPOSE[@]}" up -d --wait --wait-timeout "$WAIT_TIMEOUT"
  "${COMPOSE[@]}" run --rm create-bucket
  "${COMPOSE[@]}" run --rm load-examples
  info
}

stop() {
  "${COMPOSE[@]}" down --remove-orphans
}

reset() {
  if [[ "${1:-}" != "-y" ]]; then
    echo "This removes all the containers and ALL the data of the stack:"
    echo "  - the Docker volumes (ViewerHub and Keycloak databases, RustFS packages, Nexus)"
    echo "  - the dcm4chee folder $DCM4CHEE_DATA_DIR (LDAP, database, WildFly and DICOM storage)"
    read -r -p "Continue? [y/N] " answer
    [[ "$answer" == [yY] ]] || { echo "Cancelled"; exit 1; }
  fi
  "${COMPOSE[@]}" down --volumes --remove-orphans
  docker volume rm "${LEGACY_VOLUMES[@]}" >/dev/null 2>&1 || true
  remove_dcm4chee_data
  echo "Reset done: run '$(basename "$0") start' to initialize the stack again"
}

# The files belong to the users of the dcm4chee containers, so a container removes them, without sudo.
remove_dcm4chee_data() {
  local dir="${DCM4CHEE_DATA_DIR%/}"
  if [[ "$dir" != /*/* ]]; then
    echo "DCM4CHEE_DATA_DIR must be an absolute folder below the root, not '$DCM4CHEE_DATA_DIR': skipped" >&2
    return 1
  fi
  [[ -d "$dir" ]] || return 0
  docker run --rm -v "$(dirname "$dir"):/parent" --entrypoint /bin/sh valkey/valkey:9.2.1-alpine \
    -c "rm -rf -- \"/parent/$(basename "$dir")\""
}

info() {
  cat <<EOF

Login for every console: $ADMIN_USER / $ADMIN_PASSWORD (Nexus: admin / $ADMIN_PASSWORD)

  ViewerHub (run from the IDE)  http://localhost:8081
  Keycloak                      http://localhost:8085
  RustFS console                http://localhost:9090
  Nexus                         http://localhost:8086
  dcm4chee (no login)           http://localhost:8080/dcm4chee-arc/ui2
  WildFly console (dcm4chee)    https://localhost:9993 (self-signed certificate)
  Orthanc (no login)            http://localhost:8042
  OHIF                          http://localhost:3000
  Eureka                        http://localhost:8761
  Config server                 http://localhost:8888

  ViewerHub database            localhost:45101/$DB_NAME  $DB_USER / $DB_PASSWORD
  S3 storage                    http://localhost:9080  bucket $S3_BUCKET_NAME  key $S3_ACCESS_KEY / $S3_SECRET_KEY
EOF
}

main() {
  local command="${1:-}"
  [[ $# -gt 0 ]] && shift
  case "$command" in
    start | stop | reset | status | logs | info) ensure_env ;;
    *) usage; exit 1 ;;
  esac
  case "$command" in
    start) start ;;
    stop) stop ;;
    reset) reset "$@" ;;
    status) "${COMPOSE[@]}" ps --all ;;
    logs) "${COMPOSE[@]}" logs -f "$@" ;;
    info) info ;;
  esac
}

main "$@"
