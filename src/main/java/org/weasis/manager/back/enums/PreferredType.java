package org.weasis.manager.back.enums;

import java.util.Arrays;

public enum PreferredType {

    // Extended Config
    EXT_CFG("ext-cfg"),
    // Properties
    PROPERTY("pro"),
    // User
    ARGUMENT("arg"),
    // User group
    LAUNCH("launch"),
    // Version
    VERSION("ver");

    /**
     * Code of the enum
     */
    private final String code;

    /**
     * Constructor
     *
     * @param code Code of the enum
     */
    PreferredType(final String code) {
        this.code = code;
    }

    /**
     * Get the enum from the code in parameter
     *
     * @param code Code of the enum
     * @return TargetType found
     */
    public static PreferredType fromCode(final String code) {
        if (code != null) {
            return Arrays.stream(PreferredType.values())
                    .filter(targetType -> code.trim().equalsIgnoreCase(targetType.getCode()))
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
    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return "PreferredType{" +
                "code='" + code + '\'' +
                '}';
    }
}
