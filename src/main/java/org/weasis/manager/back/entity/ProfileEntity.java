package org.weasis.manager.back.entity;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entity for the table Profile.
 */
@Entity
@Table(name = "profile")
public class ProfileEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 6747135955614067162L;

	private Long id;

	private String name;

	@Id
	@Column(name = "id", nullable = false)
	@GeneratedValue(strategy = GenerationType.AUTO)
	public Long getId() {
		return this.id;
	}

	public void setId(Long weaProfileNId) {
		this.id = weaProfileNId;
	}

	@Basic
	@Column(name = "name", nullable = false, length = 100)
	public String getName() {
		return this.name;
	}

	public void setName(String weaProfileCName) {
		this.name = weaProfileCName;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		ProfileEntity that = (ProfileEntity) o;
		return Objects.equals(this.id, that.id) && Objects.equals(this.name, that.name);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.id, this.name);
	}

}
