package org.weasis.manager.back.entity;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import javax.persistence.Embeddable;

/**
 * Embedded key for the table Launch.
 */
@Embeddable
public class LaunchEntityPK implements Serializable {
    @Serial
    private static final long serialVersionUID = -5362144636031732832L;
    private Long targetId;
    private Long launchConfigId;
    private Long launchPreferredId;

    @JacksonXmlProperty(localName = "TargetId")
    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    @JacksonXmlProperty(localName = "LaunchConfigId")
    public Long getLaunchConfigId() {
        return launchConfigId;
    }

    public void setLaunchConfigId(Long launchConfigId) {
        this.launchConfigId = launchConfigId;
    }

    @JacksonXmlProperty(localName = "LaunchPreferredId")
    public Long getLaunchPreferredId() {
        return launchPreferredId;
    }

    public void setLaunchPreferredId(Long launchPreferredId) {
        this.launchPreferredId = launchPreferredId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LaunchEntityPK that = (LaunchEntityPK) o;
        return Objects.equals(targetId, that.targetId) &&
                Objects.equals(launchConfigId, that.launchConfigId) &&
                Objects.equals(launchPreferredId, that.launchPreferredId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(targetId, launchConfigId, launchPreferredId);
    }

    @Override public String toString() {
        return "LaunchEntityPK{" +
                "targetId=" + targetId +
                ", launchConfigId=" + launchConfigId +
                ", launchPreferredId=" + launchPreferredId +
                '}';
    }
}
