package org.weasis.manager.back.entity;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import javax.persistence.AttributeOverride;
import javax.persistence.AttributeOverrides;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * Entity for the table Launch.
 */
@Entity
@Table(name = "launch")
public class LaunchEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 2062771078581164014L;
    private LaunchEntityPK launchEntityPK;
    private LaunchConfigEntity associatedConfig;
    private LaunchPreferredEntity associatedPreferred;
    private TargetEntity associatedTarget;
    private String selection;


    @AttributeOverrides(value = {
            @AttributeOverride(name = "targetId", column = @Column(name = "target_id")),
            @AttributeOverride(name = "launchConfigId", column = @Column(name = "launch_config_id")),
            @AttributeOverride(name = "launchPreferredId", column = @Column(name = "launch_preferred_id"))})
    @EmbeddedId
    //@JacksonXmlProperty(localName = "LaunchKey")
    @JsonIgnore
    public LaunchEntityPK getLaunchEntityPK() {
        return launchEntityPK;
    }

    public void setLaunchEntityPK(LaunchEntityPK launchEntityPK) {
        this.launchEntityPK = launchEntityPK;
    }

    @Transient
    @JacksonXmlProperty(localName = "Config")
    @JsonGetter("config")
    public LaunchConfigEntity getAssociatedConfig() {
        return associatedConfig;
    }

    @JsonSetter("config")
    public void setAssociatedConfig(LaunchConfigEntity associatedConfig) {
        this.associatedConfig = associatedConfig;
    }

    @Transient
    @JacksonXmlProperty(localName = "Preferred")
    @JsonGetter("preferred")
    public LaunchPreferredEntity getAssociatedPreferred() {
        return associatedPreferred;
    }

    @JsonSetter("preferred")
    public void setAssociatedPreferred(LaunchPreferredEntity associatedPreferred) {
        this.associatedPreferred = associatedPreferred;
    }

    @Transient
    @JacksonXmlProperty(localName = "Target")
    @JsonGetter("target")
    public TargetEntity getAssociatedTarget() {
        return associatedTarget;
    }

    @JsonSetter("target")
    public void setAssociatedTarget(TargetEntity associatedTarget) {
        this.associatedTarget = associatedTarget;
    }

    @Basic
    @Column(name = "selection", nullable = false, length = 600)
    @JacksonXmlProperty(localName = "Value")
    @JsonGetter("selection")
    public String getSelection() {
        return selection;
    }

    @JsonSetter("selection")
    public void setSelection(String selection) {
        this.selection = selection;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LaunchEntity that = (LaunchEntity) o;
        return Objects.equals(launchEntityPK, that.launchEntityPK) &&
                Objects.equals(selection, that.selection);
    }

    @Override
    public int hashCode() {
        return Objects.hash(launchEntityPK, selection);
    }

    @Override public String toString() {
        return "LaunchEntity{" +
                "launchEntityPK=" + launchEntityPK +
                ", associatedConfig=" + associatedConfig +
                ", associatedPreferred=" + associatedPreferred +
                ", associatedTarget=" + associatedTarget +
                ", selection='" + selection + '\'' +
                '}';
    }
}
