package co.fm.common.framework.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.stream.Stream;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum ApiResponseResult {
    OK(0),NG(1);
    @Getter
    private final int status;

    public static ApiResponseResult of(final int status) {
        return Stream.of(ApiResponseResult.values()).filter(v -> v.status == status).findFirst().orElse(NG);
    }
}
