package org.weasis.manager.back.model.property;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Validated
public class WadoConnectorProperty {

	@NotBlank
	// wado server base url
	private String url;

	// If wado server requires http authentication
	private String login;

	private String password;

	private String transferSyntaxUid;

	private Integer compressionRate;

	private Boolean requireOnlySOPInstanceUID;

	private String additionnalParameters;

	// example: 0x11112222
	private Set<@Pattern(
			regexp = "0x[0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F]") String> overrideDicomTags;

	private Map<String, String> httpTags = new HashMap<>();

	public WadoConnectorProperty() {
	}

	public WadoConnectorProperty(String url, String login, String password, String transferSyntaxUid,
			Integer compressionRate, Boolean requireOnlySOPInstanceUID, String additionnalParameters,
			Set<@Pattern(
					regexp = "0x[0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F]") String> overrideDicomTags,
			Map<String, String> httpTags) {
		this.url = url;
		this.login = login;
		this.password = password;
		this.transferSyntaxUid = transferSyntaxUid;
		this.compressionRate = compressionRate;
		this.requireOnlySOPInstanceUID = requireOnlySOPInstanceUID;
		this.additionnalParameters = additionnalParameters;
		this.overrideDicomTags = overrideDicomTags;
		this.httpTags = httpTags;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getTransferSyntaxUid() {
		return transferSyntaxUid;
	}

	public void setTransferSyntaxUid(String transferSyntaxUid) {
		this.transferSyntaxUid = transferSyntaxUid;
	}

	public Integer getCompressionRate() {
		return compressionRate;
	}

	public void setCompressionRate(Integer compressionRate) {
		this.compressionRate = compressionRate;
	}

	public Boolean getRequireOnlySOPInstanceUID() {
		return requireOnlySOPInstanceUID;
	}

	public void setRequireOnlySOPInstanceUID(Boolean requireOnlySOPInstanceUID) {
		this.requireOnlySOPInstanceUID = requireOnlySOPInstanceUID;
	}

	public String getAdditionnalParameters() {
		return additionnalParameters;
	}

	public void setAdditionnalParameters(String additionnalParameters) {
		this.additionnalParameters = additionnalParameters;
	}

	public Set<String> getOverrideDicomTags() {
		return overrideDicomTags;
	}

	public void setOverrideDicomTags(Set<String> overrideDicomTags) {
		this.overrideDicomTags = overrideDicomTags;
	}

	public Map<String, String> getHttpTags() {
		return httpTags;
	}

	public void setHttpTags(Map<String, String> httpTags) {
		this.httpTags = httpTags;
	}

}
