package org.weasis.manager.back.model.property;

import java.util.Objects;

public class DbConnectorQueryProperty {

	private String select;

	private String accessionNumberColumn;

	private String patientIdColumn;

	private String studyInstanceUidColumn;

	private String serieInstanceUidColumn;

	private String sopInstanceUidColumn;

	public DbConnectorQueryProperty() {
	}

	public DbConnectorQueryProperty(String select, String accessionNumberColumn,
			String patientIdColumn,
			String studyInstanceUidColumn, String serieInstanceUidColumn, String sopInstanceUidColumn) {
		this.select = select;
		this.accessionNumberColumn = accessionNumberColumn;
		this.patientIdColumn = patientIdColumn;
		this.studyInstanceUidColumn = studyInstanceUidColumn;
		this.serieInstanceUidColumn = serieInstanceUidColumn;
		this.sopInstanceUidColumn = sopInstanceUidColumn;
	}

	public String getSelect() {
		return select;
	}

	public void setSelect(String select) {
		this.select = select;
	}

	public String getAccessionNumberColumn() {
		return accessionNumberColumn;
	}

	public void setAccessionNumberColumn(String accessionNumberColumn) {
		this.accessionNumberColumn = accessionNumberColumn;
	}

	public String getPatientIdColumn() {
		return patientIdColumn;
	}

	public void setPatientIdColumn(String patientIdColumn) {
		this.patientIdColumn = patientIdColumn;
	}

	public String getStudyInstanceUidColumn() {
		return studyInstanceUidColumn;
	}

	public void setStudyInstanceUidColumn(String studyInstanceUidColumn) {
		this.studyInstanceUidColumn = studyInstanceUidColumn;
	}

	public String getSerieInstanceUidColumn() {
		return serieInstanceUidColumn;
	}

	public void setSerieInstanceUidColumn(String serieInstanceUidColumn) {
		this.serieInstanceUidColumn = serieInstanceUidColumn;
	}

	public String getSopInstanceUidColumn() {
		return sopInstanceUidColumn;
	}

	public void setSopInstanceUidColumn(String sopInstanceUidColumn) {
		this.sopInstanceUidColumn = sopInstanceUidColumn;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DbConnectorQueryProperty that = (DbConnectorQueryProperty) o;
		return Objects.equals(select, that.select) && Objects.equals(accessionNumberColumn, that.accessionNumberColumn)
				&& Objects.equals(patientIdColumn, that.patientIdColumn)
				&& Objects.equals(studyInstanceUidColumn, that.studyInstanceUidColumn)
				&& Objects.equals(serieInstanceUidColumn, that.serieInstanceUidColumn)
				&& Objects.equals(sopInstanceUidColumn, that.sopInstanceUidColumn);
	}

	@Override
	public int hashCode() {
		return Objects.hash(select, accessionNumberColumn, patientIdColumn, studyInstanceUidColumn,
				serieInstanceUidColumn, sopInstanceUidColumn);
	}

}
