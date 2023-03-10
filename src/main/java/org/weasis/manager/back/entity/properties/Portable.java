package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Portable implements Serializable {

  @Serial
  private static final long serialVersionUID = -8304100344379640867L;

  @JsonProperty("dicom.directory")
  @Column(name = "weasis_portable_dicom_directory")
  private String dicomDirectory;

  public String getDicomDirectory() {
    return dicomDirectory;
  }

  public void setDicomDirectory(String dicomDirectory) {
    this.dicomDirectory = dicomDirectory;
  }
}
