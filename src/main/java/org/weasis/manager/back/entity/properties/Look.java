package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Look implements Serializable {

  @Serial
  private static final long serialVersionUID = -1753200540020277744L;

  @JsonProperty("macosx")
  @Column(name = "weasis_look_macosx")
  private String macosx;

  public String getMacosx() {
    return macosx;
  }

  public void setMacosx(String macosx) {
    this.macosx = macosx;
  }
}
