package org.weasis.manager.back.entity;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.weasis.manager.back.entity.converter.TargetTypeConverter;
import org.weasis.manager.back.enums.TargetType;

/**
 * Entity for the table Target.
 */
@Entity
@Table(name = "target")
public class TargetEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = -1699303279218857036L;
    private Long id;
    private String name;
    private TargetType type;

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.AUTO)
    @JacksonXmlProperty(localName = "Id")
    @Schema(description = "Id of the target")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "name", nullable = false,length = 100)
    @JacksonXmlProperty(localName = "Name")
    @Schema(description = "Name of the target")
    public String getName() {
        return name != null ? name.trim().toUpperCase() : null;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim().toUpperCase() : null;
    }

    @Basic
    @Column(name = "type", nullable = false, length = 100)
    @Convert(converter = TargetTypeConverter.class)
    @JacksonXmlProperty(localName = "Type")
    @Schema(description = "Type of the target")
    public TargetType getType() {
        return type;
    }

    public void setType(TargetType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TargetEntity that = (TargetEntity) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, type);
    }

    @Override public String toString() {
        return "Target {" +
                "name='" + name + '\'' +
                ", type=" + type +
                '}';
    }
}
