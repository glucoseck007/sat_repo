package co.fm.id.auth.service.impl;

import co.fm.id.auth.model.CustomUserDetails;
import co.fm.id.common.entity.Account;
import co.fm.id.common.entity.Role;
import co.fm.id.common.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final AccountRepository accountRepository;

    @Autowired
    public CustomUserDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByEmailOrPhoneNumberOrUsernameAndDeletedIsFalse(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        /*Set<GrantedAuthority> authorities = account.getRoles().stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());*/
        Role role = account.getRole();
        GrantedAuthority authority = new SimpleGrantedAuthority(role.getRoleName());

        return new CustomUserDetails(
                account.getUsername(),
                account.getPassword(),
                Collections.singleton(authority),
                account.getAccountId(),
                account.getFirstName() + " " + account.getLastName(),
                account.getEmail()
        );
    }
}
