package org.weasis.manager.back.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * Model used to send performance kpi to kibana
 */
public class PerformanceModel {

	@NotBlank(message = "User should be filled")
	private String userId;

	@NotBlank(message = "Host should be filled")
	private String host;

	@NotBlank(message = "Type should be filled")
	private String type;

	@NotBlank(message = "Series UID should be filled")
	private String seriesUID;

	@NotBlank(message = "Modality should be filled")
	private String modality;

	@NotNull(message = "Number of images should not be null")
	private Integer nbImages;

	@NotNull(message = "Size should not be null")
	private Long size;

	@NotNull(message = "Time should not be null")
	private Long time;

	@NotBlank(message = "Rate should be filled")
	private String rate;

	@NotNull(message = "Errors should not be null")
	private Integer errors;

	/**
	 * Default constructor.
	 */
	public PerformanceModel() {
		// Default constructor used for jackson mapper
	}

	/**
	 * Constructor with parameters
	 * @param userId User Id
	 * @param host Host
	 * @param type Type (ex: WADO)
	 * @param seriesUID Series UID
	 * @param modality Modality
	 * @param nbImages Number images
	 * @param size Size of the transfer
	 * @param time Duration of the transfer
	 * @param rate Rate of the transfer
	 * @param errors Number of errors during the transfer
	 */
	public PerformanceModel(String userId, String host, String type, String seriesUID, String modality,
			Integer nbImages, Long size, Long time, String rate, Integer errors) {
		this.userId = userId;
		this.host = host;
		this.type = type;
		this.seriesUID = seriesUID;
		this.modality = modality;
		this.nbImages = nbImages;
		this.size = size;
		this.time = time;
		this.rate = rate;
		this.errors = errors;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getSeriesUID() {
		return seriesUID;
	}

	public void setSeriesUID(String seriesUID) {
		this.seriesUID = seriesUID;
	}

	public String getModality() {
		return modality;
	}

	public void setModality(String modality) {
		this.modality = modality;
	}

	public Integer getNbImages() {
		return nbImages;
	}

	public void setNbImages(Integer nbImages) {
		this.nbImages = nbImages;
	}

	public Long getSize() {
		return size;
	}

	public void setSize(Long size) {
		this.size = size;
	}

	public Long getTime() {
		return time;
	}

	public void setTime(Long time) {
		this.time = time;
	}

	public String getRate() {
		return rate;
	}

	public void setRate(String rate) {
		this.rate = rate;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public Integer getErrors() {
		return errors;
	}

	public void setErrors(Integer errors) {
		this.errors = errors;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		PerformanceModel that = (PerformanceModel) o;
		return Objects.equals(userId, that.userId) && Objects.equals(host, that.host) && Objects.equals(type, that.type)
				&& Objects.equals(seriesUID, that.seriesUID) && Objects.equals(modality, that.modality)
				&& Objects.equals(nbImages, that.nbImages) && Objects.equals(size, that.size)
				&& Objects.equals(time, that.time) && Objects.equals(rate, that.rate)
				&& Objects.equals(errors, that.errors);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userId, host, type, seriesUID, modality, nbImages, size, time, rate, errors);
	}

}
