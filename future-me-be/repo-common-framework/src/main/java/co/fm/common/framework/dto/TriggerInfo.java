package co.fm.common.framework.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TriggerInfo {
    private String serviceCategory;
    private String publisher;
    private String correlationId;
    private long triggerAt;
}
