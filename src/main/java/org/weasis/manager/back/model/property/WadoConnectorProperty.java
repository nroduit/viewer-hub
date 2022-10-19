package org.weasis.manager.back.model.property;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

@Valid
public class WadoConnectorProperty {

	@NotBlank
	// wado server base url
	private String url;

	// If wado server requires http authentication
	private String login;

	private String password;

	private String transferSyntaxUid;

	private Integer compressionRate;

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

}
