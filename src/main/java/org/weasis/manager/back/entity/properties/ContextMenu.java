package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ContextMenu implements Serializable {

  @Serial
  private static final long serialVersionUID = 254077716406874534L;

  @JsonProperty("lutShape")
  @Column(name = "weasis_contextmenu_lutshape")
  private String lutShape;

  @JsonProperty("lut")
  @Column(name = "weasis_contextmenu_lut")
  private String lut;

  @JsonProperty("filter")
  @Column(name = "weasis_contextmenu_filter")
  private String filter;

  public String getLutShape() {
    return lutShape;
  }

  public void setLutShape(String lutShape) {
    this.lutShape = lutShape;
  }

  public String getLut() {
    return lut;
  }

  public void setLut(String lut) {
    this.lut = lut;
  }

  public String getFilter() {
    return filter;
  }

  public void setFilter(String filter) {
    this.filter = filter;
  }
}
