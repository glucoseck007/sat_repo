package co.fm.api.gateway;

import co.fm.common.framework.api.ApiClientService;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.util.CorrelationIdUtil;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@SpringBootTest
class RepoApiGatewayApplicationTests {
    @Autowired
    ApiClientService apiClientService;

    @Test
    void contextLoads() {
        RestApiRequestHeader headers = RestApiRequestHeader.builder()
                .xEventTime(OffsetDateTime.now())
                .xOneTimeUuid(CorrelationIdUtil.generateId())
                .build();

        Map<String,String> body = new HashMap<>();
        body.put("username","admin");
        body.put("password","admin");

        JSONObject jsonObject = new JSONObject(body);

        String response = apiClientService.sendRequest(
                "api/v1/id/auth/login", // Target URL
                HttpMethod.POST, // HTTP Method
                headers, // Headers
                jsonObject, // No body
                null // Query parameters
        );

        System.out.println("Response: " + response);
    }

}
