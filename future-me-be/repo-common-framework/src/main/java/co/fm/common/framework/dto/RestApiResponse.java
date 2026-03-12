package co.fm.common.framework.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.springframework.lang.Nullable;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor
@Builder
@ToString
@JsonInclude(value = JsonInclude.Include.NON_NULL, content = JsonInclude.Include.NON_NULL)
public class RestApiResponse<T> implements Serializable {
    @JsonProperty("result")
    private ApiResponseResult result;

    @JsonProperty("correlationId")
    private String correlationId;

    @Nullable
    @JsonProperty("errorCode")
    private String errorCode;

    @Nullable
    @JsonProperty("errorMessage")
    private String errorMessage;

    @Nullable
    @JsonProperty("data")
    private T data;

    @NonNull
    public static <T> RestApiResponse<T> of(@NonNull final Throwable cause){
        return (RestApiResponse<T>)RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .errorMessage(cause.getMessage())
                .data(null)
                .build();
    }
    @NonNull
    public static <T> RestApiResponse<T> of(@NonNull final Throwable cause, @Nullable final T data){
        return (RestApiResponse<T>)RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .errorMessage(cause.getMessage())
                .data(data)
                .build();
    }
}
