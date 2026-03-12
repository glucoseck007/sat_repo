package co.fm.common.framework.util;

import co.fm.common.framework.dto.EventPublish;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

@Log4j2
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SnsUtil {
    public static PublishResponse publishMessageToTopic(final SnsClient snsClient,
                                                        final String topicArn,
                                                        final EventPublish eventPublish,
                                                        final String data){
        log.debug("publish message to: " + topicArn);
        log.debug("publish message att: " + eventPublish.toSnsMessageAttributeValue());
        //create
        PublishRequest publishRequest = PublishRequest.builder()
                .message(data)
                .topicArn(topicArn)
                .messageAttributes(eventPublish.toSnsMessageAttributeValue())
                .build();
        //send
        PublishResponse publishResponse = snsClient.publish(publishRequest);
        log.debug(publishResponse.messageId());
        return publishResponse;
    }
}
