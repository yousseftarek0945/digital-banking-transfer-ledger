package com.qnbeyondplus.digital_banking_transfer_ledger.deposit.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.dto.DepositCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.dto.DepositResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.service.DepositService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/deposits")
@Tag(
        name = "Deposit Management",
        description = "APIs for creating account deposits"
)
public class DepositController {

    private final DepositService depositService;

    public DepositController(DepositService depositService) {
        this.depositService = depositService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create deposit",
            description = """
                    Creates a new deposit operation.
                    The deposit amount is validated and
                    applied to the target account.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Deposit created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid deposit request"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Account not found"
            )
    })
    public DepositResponse createDeposit(
            @Valid
            @RequestBody DepositCreateRequest request
    ) {
        return depositService.createDeposit(request);
    }
}