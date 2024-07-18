package org.weasis.manager.back.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entity for the table override_config.
 */
@Entity
@Table(name = "override_config")
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class OverrideConfigEntity extends AuditEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 5489704615651135697L;

	@EmbeddedId
	@JsonIgnore
	private OverrideConfigEntityPK overrideConfigEntityPK = new OverrideConfigEntityPK();

	@OneToOne
	@MapsId("packageVersionId")
	@JsonIgnore
	private PackageVersionEntity packageVersion;

	@OneToOne
	@MapsId("launchConfigId")
	@JsonIgnore
	private LaunchConfigEntity launchConfig;

	@ManyToOne
	@MapsId("targetId")
	@JsonIgnore
	private TargetEntity target;

	// =====================================
	// ========== Properties ===============
	// =====================================
	@JsonProperty("weasisPreferences")
	@JsonManagedReference
	@OneToMany(mappedBy = "overrideConfigEntity", cascade = CascadeType.ALL, orphanRemoval = true,
			fetch = FetchType.EAGER)
	private List<WeasisPropertyEntity> weasisPropertyEntities = new ArrayList<>();

	/**
	 * Copy default properties
	 * @param defaultOverrideConfig Default OverrideConfigEntity
	 */
	public void replaceNullOrNotExistingPropertiesByDefault(OverrideConfigEntity defaultOverrideConfig) {
		if (defaultOverrideConfig != null) {
			// Handle existing property with value null
			this.weasisPropertyEntities.forEach(p -> {
				WeasisPropertyEntity defaultWeasisPropertyFound = defaultOverrideConfig.getWeasisPropertyEntities()
					.stream()
					.filter(dp -> Objects.equals(p.getCode(), dp.getCode()))
					.findFirst()
					.orElse(null);
				p.replaceNullByDefault(defaultWeasisPropertyFound);
			});

			// Handle missing property whereas it is existing in default
			List<String> codesOfPropertiesToEvaluate = this.weasisPropertyEntities.stream()
				.map(WeasisPropertyEntity::getCode)
				.toList();

			List<String> missingCodes = defaultOverrideConfig.getWeasisPropertyEntities()
				.stream()
				.map(WeasisPropertyEntity::getCode)
				.filter(element -> !codesOfPropertiesToEvaluate.contains(element))
				.toList();

			List<WeasisPropertyEntity> propertiesToAdd = defaultOverrideConfig.getWeasisPropertyEntities()
				.stream()
				.filter(p -> missingCodes.contains(p.getCode()))
				.toList();

			ArrayList<WeasisPropertyEntity> modifiableList = new ArrayList<>(this.weasisPropertyEntities);
			modifiableList.addAll(propertiesToAdd.stream().map(WeasisPropertyEntity::copy).toList());
			this.setWeasisPropertyEntities(modifiableList);
		}
	}

	@Override
	public String toString() {
		return "OverrideConfigEntity{" + "packageVersion=" + this.packageVersion + ", launchConfig=" + this.launchConfig
				+ ", target=" + this.target + '}';
	}

}
