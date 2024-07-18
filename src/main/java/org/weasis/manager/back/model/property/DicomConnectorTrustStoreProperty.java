package org.weasis.manager.back.model.property;

public class DicomConnectorTrustStoreProperty {

	private String url;

	private String type;

	private String password;

	public String getUrl() {
		return this.url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getType() {
		if (this.type == null) {
			// Default value
			this.type = "JKS";
		}
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getPassword() {
		return this.password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
