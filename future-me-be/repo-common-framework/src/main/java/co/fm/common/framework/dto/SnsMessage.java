package co.fm.common.framework.dto;

import lombok.AccessLevel;

@lombok.Getter
@lombok.Setter
@lombok.AllArgsConstructor(access = AccessLevel.PRIVATE)
@lombok.NoArgsConstructor
@lombok.Builder
@lombok.ToString
public class SnsMessage<T> {
    //trigger info
    private TriggerInfo trigger;
    // api parameter
    private String httpMethod;
    private String targetUrl;
    private T data;
}
