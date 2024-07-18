/*
 *
 *  * Copyright (c) 2022-2024 Weasis Team and other contributors.
 *  *
 *  * This program and the accompanying materials are made available under the terms of the Eclipse
 *  * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 *  * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *  *
 *  * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 *
 */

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
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getSeriesUID() {
		return this.seriesUID;
	}

	public void setSeriesUID(String seriesUID) {
		this.seriesUID = seriesUID;
	}

	public String getModality() {
		return this.modality;
	}

	public void setModality(String modality) {
		this.modality = modality;
	}

	public Integer getNbImages() {
		return this.nbImages;
	}

	public void setNbImages(Integer nbImages) {
		this.nbImages = nbImages;
	}

	public Long getSize() {
		return this.size;
	}

	public void setSize(Long size) {
		this.size = size;
	}

	public Long getTime() {
		return this.time;
	}

	public void setTime(Long time) {
		this.time = time;
	}

	public String getRate() {
		return this.rate;
	}

	public void setRate(String rate) {
		this.rate = rate;
	}

	public String getHost() {
		return this.host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public Integer getErrors() {
		return this.errors;
	}

	public void setErrors(Integer errors) {
		this.errors = errors;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || this.getClass() != o.getClass()) {
			return false;
		}
		PerformanceModel that = (PerformanceModel) o;
		return Objects.equals(this.userId, that.userId) && Objects.equals(this.host, that.host)
				&& Objects.equals(this.type, that.type) && Objects.equals(this.seriesUID, that.seriesUID)
				&& Objects.equals(this.modality, that.modality) && Objects.equals(this.nbImages, that.nbImages)
				&& Objects.equals(this.size, that.size) && Objects.equals(this.time, that.time)
				&& Objects.equals(this.rate, that.rate) && Objects.equals(this.errors, that.errors);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.userId, this.host, this.type, this.seriesUID, this.modality, this.nbImages, this.size,
				this.time, this.rate, this.errors);
	}

}
