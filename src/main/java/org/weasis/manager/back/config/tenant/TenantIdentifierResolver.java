package org.weasis.manager.back.config.tenant;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class TenantIdentifierResolver
		implements CurrentTenantIdentifierResolver {

	private ThreadLocal<String> currentTenant = new ThreadLocal<>();

	public void setCurrentTenant(String tenantId) {
		currentTenant.set(tenantId);
	}

	@Override
	public String resolveCurrentTenantIdentifier() {
		return currentTenant.get();
	}

	public void clear(){
		currentTenant.remove();
	}

	@Override
	public boolean validateExistingCurrentSessions() {
		return false;
	}

}