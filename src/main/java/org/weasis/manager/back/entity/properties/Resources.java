package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Resources implements Serializable {

  @Serial
  private static final long serialVersionUID = -2363552505222681532L;

  @JsonProperty("url")
  @Column(name = "weasis_resources_url")
  private String url;

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }
}
