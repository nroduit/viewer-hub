package org.weasis.manager.back.model.manifest;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class Serie {

	private Set<Instance> instances = new HashSet<>();

	private String seriesInstanceUID;

	private String seriesDescription;

	private int seriesNumber;

	private String modality;

	private String wadoTransferSyntaxUID;

	private int wadoCompressionRate;

	private String directDownloadThumbnail;

	public Serie() {
	}

	public Serie(String seriesInstanceUID, String seriesDescription, int seriesNumber,
			String modality,
			String wadoTransferSyntaxUID, int wadoCompressionRate) {
		this.seriesInstanceUID = seriesInstanceUID;
		this.seriesDescription = seriesDescription;
		this.seriesNumber = seriesNumber;
		this.modality = modality;
		this.wadoTransferSyntaxUID = wadoTransferSyntaxUID;
		this.wadoCompressionRate = wadoCompressionRate;
	}

	public Serie(String seriesInstanceUID, String seriesDescription, int seriesNumber,
			String modality) {
		this.seriesInstanceUID = seriesInstanceUID;
		this.seriesDescription = seriesDescription;
		this.seriesNumber = seriesNumber;
		this.modality = modality;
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

	public int getSeriesNumber() {
		return seriesNumber;
	}

	public void setSeriesNumber(int seriesNumber) {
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

	public int getWadoCompressionRate() {
		return wadoCompressionRate;
	}

	public void setWadoCompressionRate(int wadoCompressionRate) {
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
		return seriesNumber == serie.seriesNumber && wadoCompressionRate == serie.wadoCompressionRate
				&& Objects.equals(instances, serie.instances) && Objects.equals(
				seriesInstanceUID, serie.seriesInstanceUID) && Objects.equals(seriesDescription,
				serie.seriesDescription) && Objects.equals(modality, serie.modality)
				&& Objects.equals(wadoTransferSyntaxUID, serie.wadoTransferSyntaxUID)
				&& Objects.equals(directDownloadThumbnail, serie.directDownloadThumbnail);
	}

	@Override
	public int hashCode() {
		return Objects.hash(instances, seriesInstanceUID, seriesDescription, seriesNumber, modality,
				wadoTransferSyntaxUID, wadoCompressionRate, directDownloadThumbnail);
	}

	public void merge(Serie serieToMerge) {
		// Retrieve instances to merge that are not already in the current serie
		Set<Instance> instancesNotAlreadyInSerie =  serieToMerge.getInstances()
				.stream()
				.filter(i -> instances.stream()
						.noneMatch(instance -> Objects.equals(i.getSopInstanceUID(), instance.getSopInstanceUID())))
				.collect(Collectors.toSet());

		// Instances not in current serie: add directly
		instances.addAll(instancesNotAlreadyInSerie);
	}
}
