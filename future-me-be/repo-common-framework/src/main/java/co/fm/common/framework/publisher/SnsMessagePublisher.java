package co.fm.common.framework.publisher;

import co.fm.common.framework.dto.SnsMessage;

public interface SnsMessagePublisher {
    boolean publish(SnsMessage<Object> request);
}
