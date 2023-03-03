// TODO: to delete not used
//package org.weasis.manager.back.config.audit;
//
//import ch.hcuge.springcloud.security.oauth2.service.JWTSecurityService;
//import javax.persistence.PrePersist;
//import javax.persistence.PreRemove;
//import javax.persistence.PreUpdate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.weasis.manager.back.entity.AuditEntity;
//
//@Component
//public class AuditUserListener {
//
//	private final JWTSecurityService jwtSecurityService;
//
//	private final String applicationName;
//
//	@Autowired
//	public AuditUserListener(JWTSecurityService jwtSecurityService,
//			@Value("${spring.application.name}") String applicationName) {
//		this.jwtSecurityService = jwtSecurityService;
//		this.applicationName = applicationName;
//	}
//
//	@PrePersist
//	@PreUpdate
//	@PreRemove
//	private void beforeAnyOperation(AuditEntity baseEntity) {
//
//		String by = this.applicationName;
//
//		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//
//		if (authentication != null && authentication.getPrincipal() != null && authentication.isAuthenticated()) {
//			by = this.jwtSecurityService.getClientId(authentication).orElse(this.applicationName);
//		}
//
//		// if(SecurityContextHolder.getContext().getAuthentication() != null &&
//		// SecurityContextHolder.getContext().getAuthentication().getPrincipal() != null)
//		// {
//		// return
//		// Optional.of(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
//		// }
//		// return Optional.of("unknown");
//
//		if (baseEntity.getCreatedBy() == null) {
//			baseEntity.setCreatedBy(by);
//		}
//		baseEntity.setModifiedBy(by);
//	}
//
//}