package co.fm.id.auth.publish;

import co.fm.id.auth.constants.KafkaTopic;
import co.fm.id.auth.dto.AccountDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ExamPublisher {
    private final KafkaTemplate<String, AccountDTO> accountKafkaTemplate;

    @Autowired
    public ExamPublisher(KafkaTemplate<String, AccountDTO> accountKafkaTemplate) {
        this.accountKafkaTemplate = accountKafkaTemplate;
    }

    public void sendMessage(AccountDTO accountDTO){
        accountKafkaTemplate.send(KafkaTopic.SYNC_ACCOUNT,accountDTO);
    }
}
