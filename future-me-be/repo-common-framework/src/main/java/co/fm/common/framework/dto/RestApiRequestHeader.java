package co.fm.common.framework.dto;

import co.fm.common.framework.validation.Required;
import co.fm.common.framework.validation.Uuid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestApiRequestHeader {
    @Required
    private OffsetDateTime xEventTime;

    @Uuid
    @Required
    private String xOneTimeUuid;
}
