package org.weasis.manager.back.model.property;

import java.util.Objects;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import org.weasis.manager.back.enums.ConnectorType;
import org.weasis.manager.back.model.validator.ValidConnectorProperty;

@NotNull
@ValidConnectorProperty
public class ConnectorProperty {

	@NotBlank
	private String id;

	private boolean active;

	@NotNull
	private ConnectorType type;

	// -------- For database --------

	private DbConnectorProperty dbConnector;

	// -------- For dicom ----------

	private DicomConnectorProperty dicomConnector;

	public ConnectorProperty(String id, boolean active, ConnectorType type, DbConnectorProperty dbConnector,
			DicomConnectorProperty dicomConnector) {
		this.id = id;
		this.active = active;
		this.type = type;
		this.dbConnector = dbConnector;
		this.dicomConnector = dicomConnector;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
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

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ConnectorProperty connector = (ConnectorProperty) o;
		return active == connector.active && Objects.equals(id, connector.id) && type == connector.type
				&& Objects.equals(dbConnector, connector.dbConnector)
				&& Objects.equals(dicomConnector, connector.dicomConnector);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, active, type, dbConnector, dicomConnector);
	}

}
