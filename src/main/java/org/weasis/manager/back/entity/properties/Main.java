package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Main implements Serializable {

  @Serial
  private static final long serialVersionUID = -5443945591032288943L;

  @JsonProperty("ui")
  @Column(name = "weasis_main_ui")
  private String ui;

  public String getUi() {
    return ui;
  }

  public void setUi(String ui) {
    this.ui = ui;
  }
}
