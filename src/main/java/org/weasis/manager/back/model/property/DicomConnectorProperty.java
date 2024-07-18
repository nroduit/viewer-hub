package org.weasis.manager.back.model.property;

import org.dcm4che3.net.QueryOption;
import org.weasis.core.util.StringUtil;
import org.weasis.dicom.param.AdvancedParams;
import org.weasis.dicom.param.DicomNode;
import org.weasis.dicom.param.TlsOptions;

import java.util.Objects;

public class DicomConnectorProperty {

	private String callingAet;

	private String aet;

	private String host;

	private Integer port;

	private DicomConnectorTlsProperty tls;

	private DicomConnectorKeyStoreProperty keyStore;

	private DicomConnectorTrustStoreProperty truststore;

	public DicomConnectorProperty() {
	}

	public DicomConnectorProperty(String callingAet, String aet, String host, Integer port,
			DicomConnectorTlsProperty tls, DicomConnectorKeyStoreProperty keyStore,
			DicomConnectorTrustStoreProperty truststore) {
		this.callingAet = callingAet;
		this.aet = aet;
		this.host = host;
		this.port = port;
		this.tls = tls;
		this.keyStore = keyStore;
		this.truststore = truststore;
	}

	public String getAet() {
		return aet;
	}

	public void setAet(String aet) {
		this.aet = aet;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public Integer getPort() {
		return port;
	}

	public void setPort(Integer port) {
		this.port = port;
	}

	public DicomConnectorTlsProperty getTls() {
		return tls;
	}

	public void setTls(DicomConnectorTlsProperty tls) {
		this.tls = tls;
	}

	public DicomConnectorKeyStoreProperty getKeyStore() {
		return keyStore;
	}

	public void setKeyStore(DicomConnectorKeyStoreProperty keyStore) {
		this.keyStore = keyStore;
	}

	public DicomConnectorTrustStoreProperty getTruststore() {
		return truststore;
	}

	public void setTruststore(DicomConnectorTrustStoreProperty truststore) {
		this.truststore = truststore;
	}

	public String getCallingAet() {
		return callingAet;
	}

	public void setCallingAet(String callingAet) {
		this.callingAet = callingAet;
	}

	public DicomNode retrieveDicomNodeFromProperties() {
		return new DicomNode(aet, host, port);

	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DicomConnectorProperty that = (DicomConnectorProperty) o;
		return Objects.equals(callingAet, that.callingAet) && Objects.equals(aet, that.aet)
				&& Objects.equals(host, that.host) && Objects.equals(port, that.port) && Objects.equals(tls, that.tls)
				&& Objects.equals(keyStore, that.keyStore) && Objects.equals(truststore, that.truststore);
	}

	@Override
	public int hashCode() {
		return Objects.hash(callingAet, aet, host, port, tls, keyStore, truststore);
	}

	public AdvancedParams retrieveAdvancedParamsFromProperties(boolean useQueryRelational) {
		AdvancedParams params = new AdvancedParams();
		if (tls != null && tls.getMode()) {
			TlsOptions tlsOptions = new TlsOptions(tls.isNeedClientAuthentication(),
					keyStore != null ? keyStore.getUrl() : StringUtil.EMPTY_STRING,
					keyStore != null ? keyStore.getType() : StringUtil.EMPTY_STRING,
					keyStore != null ? keyStore.getPassword() : StringUtil.EMPTY_STRING,
					keyStore != null ? keyStore.getKeyStorePassword() : StringUtil.EMPTY_STRING,
					truststore != null ? truststore.getUrl() : StringUtil.EMPTY_STRING,
					truststore != null ? truststore.getType() : StringUtil.EMPTY_STRING,
					truststore != null ? truststore.getPassword() : StringUtil.EMPTY_STRING);
			// params = new AdvancedParams();
			params.setTlsOptions(tlsOptions);
		}

		if (useQueryRelational) {
			params.getQueryOptions().add(QueryOption.RELATIONAL);
		}

		return params;
	}

}
