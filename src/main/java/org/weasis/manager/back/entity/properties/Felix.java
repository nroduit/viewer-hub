package org.weasis.manager.back.entity.properties;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class Felix implements Serializable {

  @Serial
  private static final long serialVersionUID = 2532056715856408588L;

  @JsonProperty("startlevel.bundle")
//  @JsonUnwrapped()
//  @JsonProperty("startlevel\\.bundle")
  @Column(name = "felix_startlevel_bundle")
  private String startlevelBundle;

  @JsonProperty("native.processor.alias.arm_le")
  @Column(name = "felix_native_processor_alias_arm_le")
  private String nativeProcessorAliasArmLe;

  @JsonProperty("log.level")
  @Column(name = "felix_log_level")
  private String logLevel;

  @JsonProperty("cache.rootdir")
  @Column(name = "felix_cache_rootdir")
  private String cacheRootDir;

  @JsonProperty("auto.start.1")
  @Column(name = "felix_auto_start_1")
  private String autoStart1;

  @JsonProperty("auto.start.2")
  @Column(name = "felix_auto_start_2")
  private String autoStart2;

  @JsonProperty("auto.start.3")
  @Column(name = "felix_auto_start_3")
  private String autoStart3;

  @JsonProperty("auto.start.5")
  @Column(name = "felix_auto_start_5")
  private String autoStart5;

  @JsonProperty("auto.start.7")
  @Column(name = "felix_auto_start_7")
  private String autoStart7;

  @JsonProperty("auto.start.10")
  @Column(name = "felix_auto_start_10")
  private String autoStart10;

  @JsonProperty("auto.start.12")
  @Column(name = "felix_auto_start_12")
  private String autoStart12;

  @JsonProperty("auto.start.15")
  @Column(name = "felix_auto_start_15")
  private String autoStart15;

  @JsonProperty("auto.start.23")
  @Column(name = "felix_auto_start_23")
  private String autoStart23;

  @JsonProperty("auto.start.30")
  @Column(name = "felix_auto_start_30")
  private String autoStart30;

  @JsonProperty("auto.start.35")
  @Column(name = "felix_auto_start_35")
  private String autoStart35;

  @JsonProperty("auto.start.40")
  @Column(name = "felix_auto_start_40")
  private String autoStart40;

  @JsonProperty("auto.start.60")
  @Column(name = "felix_auto_start_60")
  private String autoStart60;

  @JsonProperty("auto.start.70")
  @Column(name = "felix_auto_start_70")
  private String autoStart70;

  @JsonProperty("auto.start.75")
  @Column(name = "felix_auto_start_75")
  private String autoStart75;

  @JsonProperty("auto.start.85")
  @Column(name = "felix_auto_start_85")
  private String autoStart85;

  @JsonProperty("auto.start.86")
  @Column(name = "felix_auto_start_86")
  private String autoStart86;

  @JsonProperty("auto.start.100")
  @Column(name = "felix_auto_start_100")
  private String autoStart100;

  @JsonProperty("auto.start.110")
  @Column(name = "felix_auto_start_110")
  private String autoStart110;

  public String getStartlevelBundle() {
    return startlevelBundle;
  }

  public void setStartlevelBundle(String startLevelBundle) {
    this.startlevelBundle = startLevelBundle;
  }

  public String getNativeProcessorAliasArmLe() {
    return nativeProcessorAliasArmLe;
  }

  public void setNativeProcessorAliasArmLe(String nativeProcessorAliasArmLe) {
    this.nativeProcessorAliasArmLe = nativeProcessorAliasArmLe;
  }

  public String getLogLevel() {
    return logLevel;
  }

  public void setLogLevel(String logLevel) {
    this.logLevel = logLevel;
  }

  public String getCacheRootDir() {
    return cacheRootDir;
  }

  public void setCacheRootDir(String cacheRootDir) {
    this.cacheRootDir = cacheRootDir;
  }

  public String getAutoStart1() {
    return autoStart1;
  }

  public void setAutoStart1(String autoStart1) {
    this.autoStart1 = autoStart1;
  }

  public String getAutoStart2() {
    return autoStart2;
  }

  public void setAutoStart2(String autoStart2) {
    this.autoStart2 = autoStart2;
  }

  public String getAutoStart3() {
    return autoStart3;
  }

  public void setAutoStart3(String autoStart3) {
    this.autoStart3 = autoStart3;
  }

  public String getAutoStart5() {
    return autoStart5;
  }

  public void setAutoStart5(String autoStart5) {
    this.autoStart5 = autoStart5;
  }

  public String getAutoStart7() {
    return autoStart7;
  }

  public void setAutoStart7(String autoStart7) {
    this.autoStart7 = autoStart7;
  }

  public String getAutoStart10() {
    return autoStart10;
  }

  public void setAutoStart10(String autoStart10) {
    this.autoStart10 = autoStart10;
  }

  public String getAutoStart12() {
    return autoStart12;
  }

  public void setAutoStart12(String autoStart12) {
    this.autoStart12 = autoStart12;
  }

  public String getAutoStart15() {
    return autoStart15;
  }

  public void setAutoStart15(String autoStart15) {
    this.autoStart15 = autoStart15;
  }

  public String getAutoStart23() {
    return autoStart23;
  }

  public void setAutoStart23(String autoStart23) {
    this.autoStart23 = autoStart23;
  }

  public String getAutoStart30() {
    return autoStart30;
  }

  public void setAutoStart30(String autoStart30) {
    this.autoStart30 = autoStart30;
  }

  public String getAutoStart35() {
    return autoStart35;
  }

  public void setAutoStart35(String autoStart35) {
    this.autoStart35 = autoStart35;
  }

  public String getAutoStart40() {
    return autoStart40;
  }

  public void setAutoStart40(String autoStart40) {
    this.autoStart40 = autoStart40;
  }

  public String getAutoStart60() {
    return autoStart60;
  }

  public void setAutoStart60(String autoStart60) {
    this.autoStart60 = autoStart60;
  }

  public String getAutoStart70() {
    return autoStart70;
  }

  public void setAutoStart70(String autoStart70) {
    this.autoStart70 = autoStart70;
  }

  public String getAutoStart75() {
    return autoStart75;
  }

  public void setAutoStart75(String autoStart75) {
    this.autoStart75 = autoStart75;
  }

  public String getAutoStart100() {
    return autoStart100;
  }

  public void setAutoStart100(String autoStart100) {
    this.autoStart100 = autoStart100;
  }

  public String getAutoStart110() {
    return autoStart110;
  }

  public void setAutoStart110(String autoStart110) {
    this.autoStart110 = autoStart110;
  }

  public String getAutoStart85() {
    return autoStart85;
  }

  public void setAutoStart85(String autoStart85) {
    this.autoStart85 = autoStart85;
  }

  public String getAutoStart86() {
    return autoStart86;
  }

  public void setAutoStart86(String autoStart86) {
    this.autoStart86 = autoStart86;
  }
}
