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
# Kept for existing habits: same as "stack.sh start" (the former "local" argument is accepted and ignored).

[[ "${1:-local}" == "local" ]] || { echo "Only the local stack exists; see stack.sh" >&2; exit 1; }
exec "$(dirname "${BASH_SOURCE[0]}")/stack.sh" start
