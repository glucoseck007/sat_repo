package co.fm.common.framework.api.impl;

import co.fm.common.framework.api.ApiClientService;
import co.fm.common.framework.dto.RestApiRequestHeader;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApiClientServiceImpl implements ApiClientService {

    @Value("${fm.app.host}") //localhost:8080 - API GW Port
    private String host;

    private final WebClient webClient;

    @Autowired
    public ApiClientServiceImpl(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * General method for making API calls with different HTTP methods
     *
     * @param targetUrl   URL of the API
     * @param method      HTTP method (GET, POST, PUT, DELETE, etc.)
     * @param body        Request body (used for POST, PUT)
     * @param headers     RestApiRequestHeader object containing required headers
     * @param params      Query parameters (key-value pairs)
     * @return Response body as a String
     */
    @Override
    public String sendRequest(String targetUrl,
                              HttpMethod method,
                              RestApiRequestHeader headers,
                              JSONObject body,
                              Map<String, String> params) {
        try {
            // Build the URL with query parameters
            String urlWithParams = UriComponentsBuilder
                    .fromUriString(host)
                    .path(targetUrl)
                    .queryParams(CollectionUtils.toMultiValueMap(
                            params == null ? Map.of() : params.entrySet().stream()
                                    .collect(Collectors.toMap(
                                            Map.Entry::getKey,
                                            entry -> List.of(entry.getValue())
                                    ))
                    ))
                    .toUriString();

            // Initialize the request
            WebClient.RequestBodySpec request = webClient
                    .method(method)
                    .uri(urlWithParams)
                    .headers(httpHeaders -> {
                        if (headers != null) {
                            httpHeaders.add("x-event-time", headers.getXEventTime().toString());
                            httpHeaders.add("x-one-time-uuid", headers.getXOneTimeUuid());
                        }
                        httpHeaders.set("Content-Type", "application/json");
                    });

            // Add body for POST or PUT requests
            if (method == HttpMethod.POST || method == HttpMethod.PUT) {
                request.bodyValue(body.toString());
            }

            return request.retrieve()
                    .bodyToMono(String.class)
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)))
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("API request failed: " + e.getMessage(), e);
        }
    }
}
