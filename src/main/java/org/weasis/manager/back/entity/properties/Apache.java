package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Apache implements Serializable {

  @Serial
  private static final long serialVersionUID = -2313824930944666515L;

  @JsonProperty("sling.commons.log.level")
  @Column(name = "org_apache_sling_commons_log_level")
  private String slingCommonsLogLevel;

  public String getSlingCommonsLogLevel() {
    return slingCommonsLogLevel;
  }

  public void setSlingCommonsLogLevel(String slingCommonsLogLevel) {
    this.slingCommonsLogLevel = slingCommonsLogLevel;
  }
}
