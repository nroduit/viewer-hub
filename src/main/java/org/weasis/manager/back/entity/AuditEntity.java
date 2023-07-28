package org.weasis.manager.back.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Audit entity used to follow changes in the database
 */
@MappedSuperclass
@EntityListeners({ AuditingEntityListener.class })
public class AuditEntity {

	@CreatedDate
	@Column(name = "created_date", updatable = false, columnDefinition = "TIMESTAMP")
	@JsonIgnore
	private LocalDateTime createdDate;

	@LastModifiedDate
	@Column(name = "last_update", columnDefinition = "TIMESTAMP")
	@JsonIgnore
	private LocalDateTime lastUpdate;

	@CreatedBy
	@Column(name = "created_by", updatable = false)
	@JsonIgnore
	private String createdBy;

	@LastModifiedBy
	@Column(name = "modified_by")
	@JsonIgnore
	private String modifiedBy;

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public LocalDateTime getLastUpdate() {
		return lastUpdate;
	}

	public void setLastUpdate(LocalDateTime lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getModifiedBy() {
		return modifiedBy;
	}

	public void setModifiedBy(String modifiedBy) {
		this.modifiedBy = modifiedBy;
	}

}
