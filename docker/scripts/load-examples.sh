#!/bin/sh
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
# Stores the DICOM files of dicom-examples and its subfolders in dcm4chee (STOW-RS) and in Orthanc (REST API).
# Run by the load-examples job of docker-compose.local.yml; storing a file again does nothing.

set -eu

BOUNDARY=viewer-hub-example
DCM4CHEE_STOW_URL=http://arc:8080/dcm4chee-arc/aets/DCM4CHEE/rs/studies
ORTHANC_URL=http://orthanc:8042/instances

find /examples -type f -name '*.dcm' | sort | while read -r file; do
  name=${file#/examples/}
  {
    printf -- '--%s\r\nContent-Type: application/dicom\r\n\r\n' "$BOUNDARY"
    cat "$file"
    printf -- '\r\n--%s--\r\n' "$BOUNDARY"
  } > /tmp/stow-body
  curl -fsS -o /dev/null -X POST --data-binary @/tmp/stow-body \
    -H "Content-Type: multipart/related; type=\"application/dicom\"; boundary=$BOUNDARY" "$DCM4CHEE_STOW_URL"
  curl -fsS -o /dev/null -X POST --data-binary @"$file" "$ORTHANC_URL"
  echo "Stored $name in dcm4chee and Orthanc"
done
