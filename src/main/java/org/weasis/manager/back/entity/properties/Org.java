package org.weasis.manager.back.entity.properties;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Embeddable;
import javax.persistence.Embedded;

@Embeddable
public class Org implements Serializable {

  @Serial
  private static final long serialVersionUID = 1673806667300485025L;

  @Embedded
  private Osgi osgi;

  @Embedded
  private Apache apache;

  public Osgi getOsgi() {
    return osgi;
  }

  public void setOsgi(Osgi osgi) {
    this.osgi = osgi;
  }

  public Apache getApache() {
    return apache;
  }

  public void setApache(Apache apache) {
    this.apache = apache;
  }
}
