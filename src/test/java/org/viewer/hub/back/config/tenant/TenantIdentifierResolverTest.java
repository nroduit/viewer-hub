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

package org.viewer.hub.back.config.tenant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class TenantIdentifierResolverTest {

	private final TenantIdentifierResolver resolver = new TenantIdentifierResolver();

	@Test
	void resolvesDefaultTenantWhenNoConnectorIsSelected() {
		// Hibernate refuses a null tenant identifier when multi-tenancy is configured
		assertEquals(TenantIdentifierResolver.DEFAULT_TENANT, this.resolver.resolveCurrentTenantIdentifier());
		assertNull(this.resolver.getCurrentTenant());
	}

	@Test
	void resolvesSelectedConnectorUntilCleared() {
		this.resolver.setCurrentTenant("db-connector");
		assertEquals("db-connector", this.resolver.resolveCurrentTenantIdentifier());
		assertEquals("db-connector", this.resolver.getCurrentTenant());

		this.resolver.clear();
		assertEquals(TenantIdentifierResolver.DEFAULT_TENANT, this.resolver.resolveCurrentTenantIdentifier());
		assertNull(this.resolver.getCurrentTenant());
	}

}
