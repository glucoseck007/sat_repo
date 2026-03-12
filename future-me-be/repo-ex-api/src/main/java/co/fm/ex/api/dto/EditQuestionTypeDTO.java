package co.fm.ex.api.dto;

import co.fm.common.framework.validation.Required;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EditQuestionTypeDTO {
    @Required
    String id;
    @Required
    String domainId;
    @Required
    String name;
}
