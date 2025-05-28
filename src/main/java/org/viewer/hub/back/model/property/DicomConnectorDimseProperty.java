package org.viewer.hub.back.model.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.dcm4che3.net.QueryOption;
import org.springframework.validation.annotation.Validated;
import org.weasis.core.util.StringUtil;
import org.weasis.dicom.param.AdvancedParams;
import org.weasis.dicom.param.DicomNode;
import org.weasis.dicom.param.TlsOptions;

@Getter
@Setter
@Validated
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DicomConnectorDimseProperty {

	private String callingAet;

	private String aet;

	private String host;

	private Integer port;

	private DicomConnectorTlsProperty tls;

	private DicomConnectorKeyStoreProperty keyStore;

	private DicomConnectorTrustStoreProperty truststore;

	public DicomNode retrieveDicomNodeFromProperties() {
		return new DicomNode(this.aet, this.host, this.port);
	}

	public AdvancedParams retrieveAdvancedParamsFromProperties(boolean useQueryRelational) {
		AdvancedParams params = new AdvancedParams();
		if (this.tls != null && this.tls.getMode()) {
			TlsOptions tlsOptions = new TlsOptions(this.tls.isNeedClientAuthentication(),
					this.keyStore != null ? this.keyStore.getUrl() : StringUtil.EMPTY_STRING,
					this.keyStore != null ? this.keyStore.getType() : StringUtil.EMPTY_STRING,
					this.keyStore != null ? this.keyStore.getPassword() : StringUtil.EMPTY_STRING,
					this.keyStore != null ? this.keyStore.getKeyStorePassword() : StringUtil.EMPTY_STRING,
					this.truststore != null ? this.truststore.getUrl() : StringUtil.EMPTY_STRING,
					this.truststore != null ? this.truststore.getType() : StringUtil.EMPTY_STRING,
					this.truststore != null ? this.truststore.getPassword() : StringUtil.EMPTY_STRING);
			// params = new AdvancedParams();
			params.setTlsOptions(tlsOptions);
		}

		if (useQueryRelational) {
			params.getQueryOptions().add(QueryOption.RELATIONAL);
		}

		return params;
	}

}
