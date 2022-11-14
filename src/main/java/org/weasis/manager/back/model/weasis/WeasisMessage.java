package org.weasis.manager.back.model.weasis;

import lombok.extern.slf4j.Slf4j;
import org.weasis.manager.back.enums.WeasisLevelMessageType;

@Slf4j
public class WeasisMessage {

  private String title;
  private String message;
  private WeasisLevelMessageType level;

  public WeasisMessage(String title, String message, WeasisLevelMessageType level) {
    this.title = title;
    this.message = message;
    this.level = level;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public WeasisLevelMessageType getLevel() {
    return level;
  }

  public void setLevel(WeasisLevelMessageType level) {
    this.level = level;
  }

}
