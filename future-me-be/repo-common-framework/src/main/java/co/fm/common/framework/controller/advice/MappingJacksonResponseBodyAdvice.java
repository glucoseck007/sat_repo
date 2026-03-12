package co.fm.common.framework.controller.advice;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJacksonValue;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.AbstractMappingJacksonResponseBodyAdvice;

@RestControllerAdvice
@Log4j2
public class MappingJacksonResponseBodyAdvice extends AbstractMappingJacksonResponseBodyAdvice {
    @Override
    protected void beforeBodyWriteInternal(MappingJacksonValue bodyContainer,
                                           MediaType contentType,
                                           MethodParameter returnType,
                                           ServerHttpRequest request,
                                           ServerHttpResponse response) {
        final Object body = bodyContainer.getValue();

        if(body instanceof RestApiResponse){
            log.info("Response body: " + body);
            return;
        }

        if(response instanceof ServletServerHttpResponse){
            final var servletServerHttpResponse = (ServletServerHttpResponse)response;
            int status = servletServerHttpResponse.getServletResponse().getStatus();

            if(status >= 400){
                final FmErrorCode error = FmErrorCode.E500;
                bodyContainer.setValue(RestApiResponse.builder()
                        .result(ApiResponseResult.NG)
                        .correlationId(extractCorrelationId(request))
                        .errorCode(error.getCode())
                        .errorMessage(error.getMessageTemplate())
                        .build());
            }
        }

        bodyContainer.setValue(RestApiResponse.builder()
                .result(ApiResponseResult.OK)
                .correlationId(extractCorrelationId(request))
                .data(body)
                .build());
    }

    private String extractCorrelationId(final ServerHttpRequest webRequest){
        return webRequest.getHeaders().getFirst("x-one-time");
    }
}
