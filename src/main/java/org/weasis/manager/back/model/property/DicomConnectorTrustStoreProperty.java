package org.weasis.manager.back.model.property;

public class DicomConnectorTrustStoreProperty {

	private String url;

	private String type;

	private String password;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getType() {
		if (type == null) {
			// Default value
			type = "JKS";
		}
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
