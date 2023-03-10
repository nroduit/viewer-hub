package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Min implements Serializable {

  @Serial
  private static final long serialVersionUID = 6271295961433684482L;

  @JsonProperty("native.version")
  @Column(name = "weasis_min_native_version")
  private String nativeVersion;

  public String getNativeVersion() {
    return nativeVersion;
  }

  public void setNativeVersion(String nativeVersion) {
    this.nativeVersion = nativeVersion;
  }
}
