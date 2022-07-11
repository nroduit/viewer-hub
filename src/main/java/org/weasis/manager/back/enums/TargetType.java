package org.weasis.manager.back.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

/**
 * Target types.
 * <p>
 * By order of priority (from highest priority to lowest priority):
 * - HOST
 * - HOSTGROUP
 * - USER
 * - USERGROUP
 */
public enum TargetType {

    // Host
    HOST("HOST", "Host", 1),
    // Host group
    HOST_GROUP("HOSTGROUP", "Host Group", 2),
    // User
    USER("USER", "User", 3),
    // User group
    USER_GROUP("USERGROUP", "User Group", 4);

    /**
     * Code of the enum
     */
    private final String code;

    /**
     * Description of the enum
     */
    private final String description;

    /**
     * Order of the targets
     */
    private final int order;

    /**
     * Constructor
     *
     * @param code        Code of the enum
     * @param description Description of the enum
     * @param order       Order of the target for sorting purpose
     */
    TargetType(final String code, final String description, final int order) {
        this.code = code;
        this.description = description;
        this.order = order;
    }

    /**
     * Get the enum from the code in parameter
     *
     * @param code Code of the enum
     * @return TargetType found
     */
    @JsonCreator
    public static TargetType fromCode(final String code) {
        if (code != null) {
            return Arrays.stream(TargetType.values())
                    .filter(targetType -> code.trim().equalsIgnoreCase(targetType.getCode()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    /**
     * Get the enum from the description in parameter
     *
     * @param description Description of the enum
     * @return TargetType found
     */
    public static TargetType fromDescription(final String description) {
        if (description != null) {
            return Arrays.stream(TargetType.values())
                    .filter(targetType -> description.trim().equalsIgnoreCase(targetType.getDescription()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }


    /**
     * Getter for code
     *
     * @return Code of the enum
     */
    @JsonValue
    public String getCode() {
        return code;
    }

    /**
     * Getter for description
     *
     * @return Description of the enum
     */
    public String getDescription() {
        return description;
    }

    public int getOrder() {
        return order;
    }

    @Override
    public String toString() {
        return description;
    }
}
