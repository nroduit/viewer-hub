package org.weasis.manager.back.model.manifest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class Serie implements Serializable {

	@Serial
	private static final long serialVersionUID = -3455369892278940902L;

	@JacksonXmlElementWrapper(useWrapping = false)
	@JsonProperty("Instance")
	private Set<Instance> instances = new HashSet<>();

	@JacksonXmlProperty(isAttribute = true, localName = "SeriesInstanceUID")
	private String seriesInstanceUID;

	@JacksonXmlProperty(isAttribute = true, localName = "SeriesDescription")
	private String seriesDescription;

	@JacksonXmlProperty(isAttribute = true, localName = "SeriesNumber")
	private Integer seriesNumber;

	@JacksonXmlProperty(isAttribute = true, localName = "Modality")
	private String modality;

	@JacksonXmlProperty(isAttribute = true, localName = "WadoTransferSyntaxUID")
	@JsonInclude(Include.NON_EMPTY)
	private String wadoTransferSyntaxUID;

	@JacksonXmlProperty(isAttribute = true, localName = "WadoCompressionRate")
	private Integer wadoCompressionRate;

	@JacksonXmlProperty(isAttribute = true, localName = "DirectDownloadThumbnail")
	// TODO later: not implemented yet
	private String directDownloadThumbnail;

	public Serie() {
	}

	public Serie(String seriesInstanceUID, String seriesDescription, Integer seriesNumber, String modality,
			String wadoTransferSyntaxUID, Integer wadoCompressionRate) {
		this.seriesInstanceUID = seriesInstanceUID;
		this.seriesDescription = seriesDescription;
		this.seriesNumber = seriesNumber;
		this.modality = modality;
		this.wadoTransferSyntaxUID = wadoTransferSyntaxUID;
		this.wadoCompressionRate = wadoCompressionRate;
	}

	public Set<Instance> getInstances() {
		return instances;
	}

	public void setInstances(Set<Instance> instances) {
		this.instances = instances;
	}

	public String getSeriesInstanceUID() {
		return seriesInstanceUID;
	}

	public void setSeriesInstanceUID(String seriesInstanceUID) {
		this.seriesInstanceUID = seriesInstanceUID;
	}

	public String getSeriesDescription() {
		return seriesDescription;
	}

	public void setSeriesDescription(String seriesDescription) {
		this.seriesDescription = seriesDescription;
	}

	public Integer getSeriesNumber() {
		return seriesNumber;
	}

	public void setSeriesNumber(Integer seriesNumber) {
		this.seriesNumber = seriesNumber;
	}

	public String getModality() {
		return modality;
	}

	public void setModality(String modality) {
		this.modality = modality;
	}

	public String getWadoTransferSyntaxUID() {
		return wadoTransferSyntaxUID;
	}

	public void setWadoTransferSyntaxUID(String wadoTransferSyntaxUID) {
		this.wadoTransferSyntaxUID = wadoTransferSyntaxUID;
	}

	public Integer getWadoCompressionRate() {
		return wadoCompressionRate;
	}

	public void setWadoCompressionRate(Integer wadoCompressionRate) {
		this.wadoCompressionRate = wadoCompressionRate;
	}

	public String getDirectDownloadThumbnail() {
		return directDownloadThumbnail;
	}

	public void setDirectDownloadThumbnail(String directDownloadThumbnail) {
		this.directDownloadThumbnail = directDownloadThumbnail;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Serie serie = (Serie) o;
		return Objects.equals(instances, serie.instances) && Objects.equals(seriesInstanceUID, serie.seriesInstanceUID)
				&& Objects.equals(seriesDescription, serie.seriesDescription)
				&& Objects.equals(seriesNumber, serie.seriesNumber) && Objects.equals(modality, serie.modality)
				&& Objects.equals(wadoTransferSyntaxUID, serie.wadoTransferSyntaxUID)
				&& Objects.equals(wadoCompressionRate, serie.wadoCompressionRate)
				&& Objects.equals(directDownloadThumbnail, serie.directDownloadThumbnail);
	}

	@Override
	public int hashCode() {
		return Objects.hash(instances, seriesInstanceUID, seriesDescription, seriesNumber, modality,
				wadoTransferSyntaxUID, wadoCompressionRate, directDownloadThumbnail);
	}

	@Override
	public String toString() {
		return "Serie{" +
				"instances=" + instances +
				", seriesInstanceUID='" + seriesInstanceUID + '\'' +
				", seriesDescription='" + seriesDescription + '\'' +
				", seriesNumber=" + seriesNumber +
				", modality='" + modality + '\'' +
				", wadoTransferSyntaxUID='" + wadoTransferSyntaxUID + '\'' +
				", wadoCompressionRate=" + wadoCompressionRate +
				", directDownloadThumbnail='" + directDownloadThumbnail + '\'' +
				'}';
	}

	/**
	 * Merge the current serie with the serie in parameter
	 * @param serieToMerge Serie to merge
	 */
	public void merge(Serie serieToMerge) {
		// Retrieve instances to merge that are not already in the current serie
		Set<Instance> instancesNotAlreadyInSerie = serieToMerge.getInstances().stream()
				.filter(i -> instances.stream()
						.noneMatch(instance -> Objects.equals(i.getSopInstanceUID(), instance.getSopInstanceUID())))
				.collect(Collectors.toSet());

		// Instances not in current serie: add directly
		instances.addAll(instancesNotAlreadyInSerie);
	}
}
