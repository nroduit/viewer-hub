package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Framework implements Serializable {

  @Serial
  private static final long serialVersionUID = 6847621269304857059L;

  @JsonProperty("system.packages.extra")
  @Column(name = "org_osgi_framework_system_packages_extra")
  private String systemPackagesExtra;

  // TODO to fix
//  @JsonProperty("storage")
//  @Column(name = "org_osgi_framework_storage")
//  private String storage;

  @JsonProperty("storage.clean")
  @Column(name = "org_osgi_framework_storage_clean")
  private String storageClean;

  @JsonProperty("startlevel.beginning")
  @Column(name = "org_osgi_framework_startlevel_beginning")
  private String startLevelBeginning;

  public String getSystemPackagesExtra() {
    return systemPackagesExtra;
  }

  public void setSystemPackagesExtra(String systemPackagesExtra) {
    this.systemPackagesExtra = systemPackagesExtra;
  }

//  public String getStorage() {
//    return storage;
//  }
//
//  public void setStorage(String storage) {
//    this.storage = storage;
//  }

  public String getStorageClean() {
    return storageClean;
  }

  public void setStorageClean(String storageClean) {
    this.storageClean = storageClean;
  }

  public String getStartLevelBeginning() {
    return startLevelBeginning;
  }

  public void setStartLevelBeginning(String startLevelBeginning) {
    this.startLevelBeginning = startLevelBeginning;
  }
}
