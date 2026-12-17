/*
 *  Copyright (c) 2022-2025 Weasis Team and other contributors.
 *
 *  This program and the accompanying materials are made available under the terms of the Eclipse
 *  Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 *  SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

package org.viewer.hub.back.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.viewer.hub.back.controller.exception.ParameterException;
import org.viewer.hub.back.entity.TargetEntity;
import org.viewer.hub.back.enums.TargetType;
import org.viewer.hub.back.service.GroupService;
import org.viewer.hub.back.service.LaunchPreferenceService;
import org.viewer.hub.back.service.TargetService;

class TargetControllerTest {

	private static final String TARGET_NAME = "pc-1234";

	private final TargetService targetService = mock(TargetService.class);

	private final GroupService groupService = mock(GroupService.class);

	private final TargetController targetController = new TargetController(this.targetService,
			mock(LaunchPreferenceService.class), this.groupService);

	@Test
	void givenTargetDeletedSinceTheCheck_whenDeleteTarget_thenParameterException() {
		when(this.targetService.retrieveTargetByName(TARGET_NAME)).thenReturn(null);

		assertThrows(ParameterException.class, () -> this.targetController.deleteTarget(TARGET_NAME));

		verify(this.targetService, never()).deleteTarget(any());
	}

	@Test
	void givenExistingTarget_whenDeleteTarget_thenAssociationsAndTargetDeleted() {
		TargetEntity target = new TargetEntity();
		target.setName(TARGET_NAME);
		target.setType(TargetType.HOST);
		when(this.targetService.retrieveTargetByName(TARGET_NAME)).thenReturn(target);

		this.targetController.deleteTarget(TARGET_NAME);

		verify(this.groupService).deleteMemberAssociation(target);
		verify(this.targetService).deleteTarget(target);
	}

}
