package co.fm.ex.api;

import co.fm.ex.common.entity.Account;
import co.fm.ex.common.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RepoExApiApplicationTests {

    @Autowired
    AccountRepository accountRepository;
    @Test
    void contextLoads() {
        Account account = Account.builder()
                .username("DangCH2")
                .email("dangch2@gmail.com")
                .firstname("Dang2")
                .lastname("Chu")
                .phoneNumber("09412292277")
                .build();

        System.out.println(accountRepository.save(account));
    }

    @Test
    void testUpdate(){
        Account account = accountRepository.findByUsernameAndDeletedIsFalse("DangCH2").get();
        account.setPhoneNumber("09112228884");
        accountRepository.save(account);
    }

    @Test
    void testSelect(){
        Account account = accountRepository.findByUsernameAndDeletedIsFalse("DangCH3").get();
        System.out.println(account.getCreatedAt());
    }
}
