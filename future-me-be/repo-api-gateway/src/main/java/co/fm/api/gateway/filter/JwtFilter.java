package co.fm.api.gateway.filter;

import co.fm.api.gateway.util.JwtInternalPrivateUtil;
import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.util.JwtPublicUtil;
import co.fm.api.gateway.util.PublicUrl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
public class JwtFilter implements GlobalFilter, Ordered {

    private final JwtPublicUtil jwtPublicUtil;
    private final ObjectMapper objectMapper;

    private final JwtInternalPrivateUtil jwtInternalPrivateUtil;

    @Autowired
    public JwtFilter(JwtPublicUtil jwtPublicUtil, ObjectMapper objectMapper, JwtInternalPrivateUtil jwtInternalPrivateUtil) {
        this.jwtPublicUtil = jwtPublicUtil;
        this.objectMapper = objectMapper;
        this.jwtInternalPrivateUtil = jwtInternalPrivateUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst("x-one-time-uuid");
        String internalToken = jwtInternalPrivateUtil.generateToken(1000 * 60);
        ServerHttpRequest mutatedRequest = null;
        String path = exchange.getRequest().getURI().getPath();

        if (PublicUrl.EXCLUDED_PATHS.stream().noneMatch(path::contains)) {
            // Lấy cookie có tên "access" từ request
            HttpCookie tokenCookie = exchange.getRequest().getCookies().getFirst("access");
            if (tokenCookie == null) {
                RestApiResponse<Object> response = RestApiResponse.builder()
                        .result(ApiResponseResult.NG)
                        .correlationId(correlationId)
                        .errorCode(FmErrorCode.E241.getCode())
                        .errorMessage(FmErrorCode.E241.getMessageTemplate())
                        .build();
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                try {
                    String jsonResponse = objectMapper.writeValueAsString(response);
                    DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(jsonResponse.getBytes(StandardCharsets.UTF_8));
                    return exchange.getResponse().writeWith(Mono.just(buffer));
                } catch (Exception e) {
                    return Mono.error(e);
                }
            }
            String token = tokenCookie.getValue();
            //Verify Token
            if (jwtPublicUtil.isTokenExpired(token)) {
                RestApiResponse<Object> response = RestApiResponse.builder()
                        .result(ApiResponseResult.NG)
                        .correlationId(correlationId)
                        .errorCode(FmErrorCode.E241.getCode())
                        .errorMessage(FmErrorCode.E241.getMessageTemplate())
                        .build();
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                try {
                    String jsonResponse = objectMapper.writeValueAsString(response);
                    DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(jsonResponse.getBytes(StandardCharsets.UTF_8));
                    return exchange.getResponse().writeWith(Mono.just(buffer));
                } catch (Exception e) {
                    return Mono.error(e);
                }
            }
            mutatedRequest = exchange.getRequest().mutate()
                    .header("Authorization", "Bearer " + token)
                    .header("X-Internal-Token", internalToken)
                    .build();
        }

        // Thêm header "Authorization" với giá trị "Bearer {token}"
        mutatedRequest = exchange.getRequest().mutate()
                .header("X-Internal-Token", internalToken)
                .build();


        exchange = exchange.mutate().request(mutatedRequest).build();

        return chain.filter(exchange);
    }

    // Đảm bảo filter được chạy sớm
    @Override
    public int getOrder() {
        return -1;
    }
}

