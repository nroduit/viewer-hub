package org.weasis.manager.back.model.property;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

@Validated
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OAuth2AuthenticationProperty {

	// Wado url: if request is authenticated, use this url to retrieve images by adding
	// the oauth2 authenticated
	// request access token in the manifest in order for Weasis to retrieve the images =>
	// arc query / http tags
	@NotBlank
	private String url;

}
