package co.fm.common.framework.publisher.impl;

import co.fm.common.framework.dto.SnsMessage;
import co.fm.common.framework.publisher.SnsMessagePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SnsMessagePublisherImpl implements SnsMessagePublisher {
    @Override
    public boolean publish(SnsMessage<Object> request) {
        return false;
    }
}
