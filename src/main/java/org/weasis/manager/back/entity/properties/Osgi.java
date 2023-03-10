package org.weasis.manager.back.entity.properties;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Embeddable;
import javax.persistence.Embedded;

@Embeddable
public class Osgi implements Serializable {

  @Serial
  private static final long serialVersionUID = -5721051374667691688L;

  @Embedded
  private Framework framework;

  public Framework getFramework() {
    return framework;
  }

  public void setFramework(Framework framework) {
    this.framework = framework;
  }
}
