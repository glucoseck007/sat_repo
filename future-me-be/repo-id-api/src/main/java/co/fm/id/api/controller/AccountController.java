package co.fm.id.api.controller;


import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.api.dto.AccountDTO;
import co.fm.id.api.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;

    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/info")
    public ResponseEntity<RestApiResponse<Object>> getMyInfo(
            @Valid @CustomHeaderModel RestApiRequestHeader header
    ) {
        return accountService.getMyInfo(header);
    }

    @GetMapping("/manager/all")
    public ResponseEntity<RestApiResponse<Object>> getAllAccounts(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "accountStatus", required = false) String accountStatus,
            @RequestParam(value = "pageNumber", required = false, defaultValue = "1") int pageNumber,
            @RequestParam(value = "pageSize", required = false, defaultValue = "30") int pageSize
    ) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
        return accountService.getAll(header, pageable, role, fullName, phoneNumber, email, accountStatus);
    }

    @GetMapping("/manager/{accountId}/get-details")
    public ResponseEntity<RestApiResponse<Object>> getDetails(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String accountId
    ){
        return accountService.getAccountDetailsByAccountId(header, accountId);
    }

    @PutMapping("/info/update")
    public ResponseEntity<RestApiResponse<Object>> updateAccount(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody AccountDTO requestBody
    ){
        return accountService.updateAccount(header, requestBody);
    }

    @GetMapping("/manager/get-number-of-accounts")
    public ResponseEntity<RestApiResponse<Object>> getNumberOfAccounts(
            @Valid @CustomHeaderModel RestApiRequestHeader header
    ) {
        return accountService.getNumberOfAccounts(header);
    }
}
