package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Clean implements Serializable {

  @Serial
  private static final long serialVersionUID = 7585327579125324418L;

  @JsonProperty("previous.version")
  @Column(name = "weasis_clean_previous_version")
  private String previousVersion;

  public String getPreviousVersion() {
    return previousVersion;
  }

  public void setPreviousVersion(String previousVersion) {
    this.previousVersion = previousVersion;
  }
}
