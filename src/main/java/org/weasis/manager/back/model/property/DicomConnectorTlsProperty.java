package org.weasis.manager.back.model.property;

public class DicomConnectorTlsProperty {

  private boolean mode;
  private boolean needClientAuthentication;

  public boolean getMode() {
    return mode;
  }

  public void setMode(boolean mode) {
    this.mode = mode;
  }

  public boolean isNeedClientAuthentication() {
    return needClientAuthentication;
  }

  public void setNeedClientAuthentication(boolean needClientAuthentication) {
    this.needClientAuthentication = needClientAuthentication;
  }
}
