package com.qnbeyondplus.digital_banking_transfer_ledger.account.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.dto.AccountBalanceResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.dto.AccountCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.dto.AccountResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(
        name = "Account Management",
        description = "APIs for creating and retrieving customer accounts"
)
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    @PostMapping("/customers/{customerId}/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create account",
            description = """
                    Creates a new bank account for a customer.
                    The account is created after validating
                    customer existence and account information.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Account created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid account data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public AccountResponse createAccount(
            @Parameter(
                    description = "Customer identifier",
                    example = "1"
            )
            @PathVariable Long customerId,

            @Valid
            @RequestBody AccountCreateRequest request
    ) {
        return accountService.createAccount(customerId, request);
    }


    @GetMapping("/customers/{customerId}/accounts")
    @Operation(
            summary = "Get customer accounts",
            description = "Retrieves all accounts belonging to a customer"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Accounts retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public List<AccountResponse> getCustomerAccounts(
            @Parameter(
                    description = "Customer identifier",
                    example = "1"
            )
            @PathVariable Long customerId
    ) {
        return accountService.getCustomerAccounts(customerId);
    }


    @GetMapping("/accounts/{accountId}")
    @Operation(
            summary = "Get account by ID",
            description = "Retrieves account details using account identifier"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Account found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    public AccountResponse getAccount(
            @Parameter(
                    description = "Account identifier",
                    example = "1"
            )
            @PathVariable Long accountId
    ) {
        return accountService.getAccount(accountId);
    }


    @GetMapping("/accounts/{accountId}/balance")
    @Operation(
            summary = "Get account balance",
            description = "Retrieves current account balance and available balance"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Balance retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    public AccountBalanceResponse getAccountBalance(
            @Parameter(
                    description = "Account identifier",
                    example = "1"
            )
            @PathVariable Long accountId
    ) {
        return accountService.getAccountBalance(accountId);
    }
}