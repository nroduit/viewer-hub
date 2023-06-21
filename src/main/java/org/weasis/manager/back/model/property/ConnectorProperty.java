package org.weasis.manager.back.model.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.validator.ValidConnectorProperty;

import java.util.Objects;

@NotNull
@ValidConnectorProperty
public class ConnectorProperty {

	private String id;

	@NotNull
	private ConnectorType type;

	// -------- Wado --------
	@Valid
	@NotNull
	private WadoConnectorProperty wado;

	// -------- For database --------

	private DbConnectorProperty dbConnector;

	// -------- For dicom ----------

	private DicomConnectorProperty dicomConnector;

	public ConnectorProperty(String id, ConnectorType type, WadoConnectorProperty wado, DbConnectorProperty dbConnector,
			DicomConnectorProperty dicomConnector) {
		this.id = id;
		this.type = type;
		this.wado = wado;
		this.dbConnector = dbConnector;
		this.dicomConnector = dicomConnector;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public ConnectorType getType() {
		return type;
	}

	public void setType(ConnectorType type) {
		this.type = type;
	}

	public DbConnectorProperty getDbConnector() {
		return dbConnector;
	}

	public void setDbConnector(DbConnectorProperty dbConnector) {
		this.dbConnector = dbConnector;
	}

	public DicomConnectorProperty getDicomConnector() {
		return dicomConnector;
	}

	public void setDicomConnector(DicomConnectorProperty dicomConnector) {
		this.dicomConnector = dicomConnector;
	}

	public WadoConnectorProperty getWado() {
		return wado;
	}

	public void setWado(@Valid WadoConnectorProperty wado) {
		this.wado = wado;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ConnectorProperty that = (ConnectorProperty) o;
		return Objects.equals(id, that.id) && type == that.type && Objects.equals(wado, that.wado)
				&& Objects.equals(dbConnector, that.dbConnector) && Objects.equals(dicomConnector, that.dicomConnector);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, type, wado, dbConnector, dicomConnector);
	}

}
