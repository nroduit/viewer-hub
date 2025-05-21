package org.viewer.hub.back.model.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@NoArgsConstructor
@Validated
public class WeasisConnectorProperty {

	@Valid
	@NotNull
	private WeasisManifestConnectorProperty manifest;

}
