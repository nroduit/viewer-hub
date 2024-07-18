package org.weasis.manager.back.model.property;

public class DicomConnectorTlsProperty {

	private boolean mode;

	private boolean needClientAuthentication;

	public boolean getMode() {
		return this.mode;
	}

	public void setMode(boolean mode) {
		this.mode = mode;
	}

	public boolean isNeedClientAuthentication() {
		return this.needClientAuthentication;
	}

	public void setNeedClientAuthentication(boolean needClientAuthentication) {
		this.needClientAuthentication = needClientAuthentication;
	}

}
