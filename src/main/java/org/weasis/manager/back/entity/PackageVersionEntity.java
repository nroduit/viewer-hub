package org.weasis.manager.back.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entity for the table package version.
 */
@Entity
@Table(name = "package_version")
public class PackageVersionEntity extends AuditEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 8209781345903940843L;

	private Long id;

	private String versionNumber;

	private String qualifier;

	private String i18nVersion;

	private String description;

	@Id
	@Column(name = "id", nullable = false)
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Schema(description = "Id of the package version")
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getVersionNumber() {
		return versionNumber;
	}

	public void setVersionNumber(String versionNumber) {
		this.versionNumber = versionNumber;
	}

	public String getQualifier() {
		return qualifier;
	}

	public void setQualifier(String qualifier) {
		this.qualifier = qualifier;
	}

	public String getI18nVersion() {
		return i18nVersion;
	}

	public void setI18nVersion(String i18nVersion) {
		this.i18nVersion = i18nVersion;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		PackageVersionEntity that = (PackageVersionEntity) o;
		return Objects.equals(id, that.id) && Objects.equals(versionNumber, that.versionNumber)
				&& Objects.equals(qualifier, that.qualifier) && Objects.equals(i18nVersion, that.i18nVersion)
				&& Objects.equals(description, that.description);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, versionNumber, qualifier, i18nVersion, description);
	}

	@Override
	public String toString() {
		return "PackageVersionEntity{" + "id=" + id + ", versionNumber='" + versionNumber + '\'' + ", qualifier='"
				+ qualifier + '\'' + ", i18nVersion='" + i18nVersion + '\'' + ", description='" + description + '\''
				+ '}';
	}

}
