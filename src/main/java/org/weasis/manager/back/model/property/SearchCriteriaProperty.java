package org.weasis.manager.back.model.property;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;
import org.weasis.manager.back.enums.QueryLevelType;

import java.util.Set;

@Getter
@Setter
@Validated
@EqualsAndHashCode
@AllArgsConstructor
public class SearchCriteriaProperty {

    @NotNull
    // Used to deactivate some search criteria levels
    private Set<QueryLevelType> deactivated;
}
