package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class All implements Serializable {

  @Serial
  private static final long serialVersionUID = -7729866962404100959L;

  @JsonProperty("cinetoolbar.visible")
  @Column(name = "weasis_all_cinetoolbar_visible")
  private String cinetoolbarVisible;

  @JsonProperty("keyobjecttoolbar.visible")
  @Column(name = "weasis_all_keyobjecttoolbar_visible")
  private String keyobjecttoolbarVisible;

  public String getCinetoolbarVisible() {
    return cinetoolbarVisible;
  }

  public void setCinetoolbarVisible(String cinetoolbarVisible) {
    this.cinetoolbarVisible = cinetoolbarVisible;
  }

  public String getKeyobjecttoolbarVisible() {
    return keyobjecttoolbarVisible;
  }

  public void setKeyobjecttoolbarVisible(String keyobjecttoolbarVisible) {
    this.keyobjecttoolbarVisible = keyobjecttoolbarVisible;
  }
}
