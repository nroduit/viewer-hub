package org.weasis.manager.back.entity;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * Entity for the table Launch_Preferred.
 */
@Entity
@Table(name = "launch_preferred")
public class LaunchPreferredEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = -7558561962605601785L;
    private Long id;
    private String name;
    private String type;

    @Id
    @Column(name = "id", nullable = false, precision = 0)
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(localName = "Id")
    @Schema(description = "Launch Preferred Id")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "name", nullable = false, length = 100)
    @JacksonXmlProperty(localName = "Name")
    @Schema(description = "Launch Preferred Name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Basic
    @Column(name = "type", nullable = false, length = 100)
    @JacksonXmlProperty(localName = "Type")
    @Schema(description = "Launch Preferred Type")
    public String getType() {
        return type;
    }

    public void setType(String category) {
        this.type = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LaunchPreferredEntity that = (LaunchPreferredEntity) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(type, that.type) &&
                Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, type);
    }
}
