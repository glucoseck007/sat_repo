package co.fm.common.framework.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@lombok.Getter
@lombok.NoArgsConstructor
@lombok.ToString
public final class ValidationErrors implements Serializable {

    private final List<ValidationError> errors = new ArrayList<>();

    public boolean addError(final ValidationError error) {
        return errors.add(error);
    }

    public boolean addAllErrors(final Collection<ValidationError> errors) {
        return errors.addAll(errors);
    }

    public boolean hasError() {
        return !errors.isEmpty();
    }
}