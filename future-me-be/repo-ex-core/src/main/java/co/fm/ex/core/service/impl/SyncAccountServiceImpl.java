package co.fm.ex.core.service.impl;

import co.fm.ex.common.entity.Account;
import co.fm.ex.common.repository.AccountRepository;
import co.fm.ex.core.dto.AccountDTO;
import co.fm.ex.core.service.SyncAccountService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Log4j2
public class SyncAccountServiceImpl implements SyncAccountService {
    private final AccountRepository accountRepository;

    @Autowired
    public SyncAccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void syncAccount(AccountDTO accountDTO) {
        Optional<Account> account = accountRepository.findByAccountIdAndDeletedIsFalse(accountDTO.getAccountId());
        if(account.isPresent()){
            syncUpdateAccount(account.get(),accountDTO);
        }else{
            syncInsertAccount(accountDTO);
        }

    }

    private void syncUpdateAccount(Account account,AccountDTO accountDTO){
        account.setUsername(accountDTO.getUsername());
        account.setEmail(accountDTO.getEmail());
        account.setFirstname(accountDTO.getFirstname());
        account.setLastname(accountDTO.getLastname());
        account.setPhoneNumber(accountDTO.getPhoneNumber());
        account.setAddress(account.getAddress());
        account.setDob(account.getDob());

        accountRepository.save(account);
    }

    private void syncInsertAccount(AccountDTO accountDTO){
        Account account = Account.builder()
                .accountId(accountDTO.getAccountId())
                .username(accountDTO.getUsername())
                .email(accountDTO.getEmail())
                .firstname(accountDTO.getFirstname())
                .lastname(accountDTO.getLastname())
                .phoneNumber(accountDTO.getPhoneNumber())
                .address(accountDTO.getAddress())
                .dob(accountDTO.getDob())
                .build();
        accountRepository.save(account);

    }
}
