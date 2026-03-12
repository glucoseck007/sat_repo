package co.fm.common.framework.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;

import java.util.Map;

public interface EventPublish {
    Map<String, MessageAttributeValue> toSnsMessageAttributeValue();
    String toJson() throws JsonProcessingException;
}
