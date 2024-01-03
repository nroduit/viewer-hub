package org.weasis.manager.back.model.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.validator.ValidConnectorProperty;

@NotNull
@ValidConnectorProperty
@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
public class ConnectorProperty {

	private String id;

	@NotNull
	private ConnectorType type;

	// -------- Wado --------
	@Valid
	@NotNull
	private SearchCriteriaProperty searchCriteria;

	// -------- Wado --------
	@Valid
	@NotNull
	private WadoConnectorProperty wado;

	// -------- For database --------

	private DbConnectorProperty dbConnector;

	// -------- For dicom ----------

	private DicomConnectorProperty dicomConnector;

}
