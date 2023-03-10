package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Help implements Serializable {

  @Serial
  private static final long serialVersionUID = -3926289820679169475L;

  @JsonProperty("online")
  @Column(name = "weasis_help_online")
  private String online;

  @JsonProperty("shortcuts")
  @Column(name = "weasis_help_shortcuts")
  private String shortcuts;

  public String getOnline() {
    return online;
  }

  public void setOnline(String online) {
    this.online = online;
  }

  public String getShortcuts() {
    return shortcuts;
  }

  public void setShortcuts(String shortcuts) {
    this.shortcuts = shortcuts;
  }
}
