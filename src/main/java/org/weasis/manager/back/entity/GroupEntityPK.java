package org.weasis.manager.back.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import javax.persistence.Embeddable;

/**
 * Embeddable key the table groups.
 */
@Embeddable
public class GroupEntityPK implements Serializable {
    @Serial
    private static final long serialVersionUID = 5375828745972704512L;

    @Schema(description = "Id of the group target")
    private Long groupId;

    @Schema(description = "Id of the member target")
    private Long memberId;

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GroupEntityPK that = (GroupEntityPK) o;
        return Objects.equals(groupId, that.groupId) &&
                Objects.equals(memberId, that.memberId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, memberId);
    }
}
