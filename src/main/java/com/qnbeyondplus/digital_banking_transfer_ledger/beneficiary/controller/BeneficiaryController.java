package com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.dto.BeneficiaryCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.dto.BeneficiaryResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.service.BeneficiaryService;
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
@RequestMapping("/customers/{customerId}/beneficiaries")
@Tag(
        name = "Beneficiary Management",
        description = "APIs for creating and retrieving customer beneficiaries"
)
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create beneficiary",
            description = """
                    Creates a new beneficiary for a customer.
                    The beneficiary account information is validated
                    before creation.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Beneficiary created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid beneficiary request"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public BeneficiaryResponse createBeneficiary(
            @Parameter(
                    description = "Customer identifier",
                    example = "1"
            )
            @PathVariable Long customerId,

            @Valid
            @RequestBody BeneficiaryCreateRequest request
    ) {
        return beneficiaryService.createBeneficiary(customerId, request);
    }


    @GetMapping
    @Operation(
            summary = "Get customer beneficiaries",
            description = "Retrieves all beneficiaries linked to a customer"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Beneficiaries retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public List<BeneficiaryResponse> getCustomerBeneficiaries(
            @Parameter(
                    description = "Customer identifier",
                    example = "1"
            )
            @PathVariable Long customerId
    ) {
        return beneficiaryService.getCustomerBeneficiaries(customerId);
    }
}