package co.fm.id.api.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AccountDetailsDTO extends AccountDTO {

    private Object details;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ParentDetails {
        private List<AccountDTO> children;
    }
}
