package co.fm.ex.core.consumer;

import co.fm.ex.core.dto.AccountDTO;
import co.fm.ex.core.service.SyncAccountService;
import co.fm.ex.core.util.KafkaTopic;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class SyncAccountConsumer {

    private SyncAccountService syncAccountService;

    @Autowired
    public SyncAccountConsumer(SyncAccountService syncAccountService) {
        this.syncAccountService = syncAccountService;
    }

    @KafkaListener(
            topics = KafkaTopic.SYNC_ACCOUNT,
            groupId = "future-me",
            containerFactory = "accountKafkaListenerContainerFactory"
    )
    public void handleAccount(AccountDTO account) {
        log.info(account);
        syncAccountService.syncAccount(account);
    }
}
