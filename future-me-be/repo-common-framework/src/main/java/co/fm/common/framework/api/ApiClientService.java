package co.fm.common.framework.api;

import co.fm.common.framework.dto.RestApiRequestHeader;
import org.json.JSONObject;
import org.springframework.http.HttpMethod;

import java.util.Map;

public interface ApiClientService {
    String sendRequest(String targetUrl, HttpMethod method, RestApiRequestHeader headers, JSONObject body, Map<String, String> params);
}
