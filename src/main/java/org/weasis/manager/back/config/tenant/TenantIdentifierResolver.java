package org.weasis.manager.back.config.tenant;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Use to identify the tenant to use.
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver {

	// Current tenant: ThreadLocal is used to prevent modifications of other requests'
	// tenants
	private final ThreadLocal<String> currentTenant; // = new ThreadLocal<>();

	public TenantIdentifierResolver() {
		this.currentTenant = new ThreadLocal<>();
	}

	public void setCurrentTenant(String tenantId) {
		currentTenant.set(tenantId);
	}

	@Override
	public String resolveCurrentTenantIdentifier() {
		return currentTenant.get();
	}

	public void clear() {
		currentTenant.remove();
	}

	@Override
	public boolean validateExistingCurrentSessions() {
		return false;
	}

}