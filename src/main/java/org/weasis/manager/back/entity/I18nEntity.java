package org.weasis.manager.back.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entity for the table i18n.
 */
@Entity
@Table(name = "i18n")
@Getter
@Setter
@ToString
public class I18nEntity extends AuditEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = -1074952224312969585L;

	@Id
	@Column(name = "id", nullable = false)
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Schema(description = "Id of the i18n version")
	private Long id;

	private String versionNumber;

	private String qualifier;

	private String description;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		I18nEntity that = (I18nEntity) o;
		return Objects.equals(id, that.id) && Objects.equals(versionNumber, that.versionNumber)
				&& Objects.equals(qualifier, that.qualifier) && Objects.equals(description, that.description);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, versionNumber, qualifier, description);
	}

}
