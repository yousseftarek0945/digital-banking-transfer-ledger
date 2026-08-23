package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.dto.TransferCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.dto.TransferResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
@Tag(
        name = "Transfer Management",
        description = "APIs for creating, retrieving, approving, rejecting and reversing transfers"
)
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create transfer",
            description = """
                    Creates a new bank transfer.
                    The request validates:
                    - Source account availability
                    - Destination account existence
                    - Transfer limits
                    - Idempotency key uniqueness
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Transfer created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid transfer request"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Source or destination account not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Duplicate idempotency key"
            )
    })
    public TransferResponse createTransfer(
            @Parameter(
                    description = "Unique key used to prevent duplicate transfer processing",
                    required = true,
                    example = "transfer-request-001"
            )
            @RequestHeader("Idempotency-Key") String idempotencyKey,

            @Valid
            @RequestBody TransferCreateRequest request
    ) {
        return transferService.createTransfer(
                request,
                idempotencyKey
        );
    }


    @GetMapping("/{transferId}")
    @Operation(
            summary = "Get transfer by ID",
            description = "Retrieves transfer details using transfer identifier"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transfer found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Transfer not found"
            )
    })
    public TransferResponse getTransfer(
            @Parameter(
                    description = "Transfer identifier",
                    example = "1"
            )
            @PathVariable Long transferId
    ) {
        return transferService.getTransfer(transferId);
    }


    @GetMapping("/customer/{customerId}")
    @Operation(
            summary = "Get customer transfers",
            description = "Retrieves all transfers created by a customer with pagination support"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transfers retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public Page<TransferResponse> getCustomerTransfers(
            @Parameter(
                    description = "Customer identifier",
                    example = "1"
            )
            @PathVariable Long customerId,

            @Parameter(
                    description = "Pagination information"
            )
            Pageable pageable
    ) {
        return transferService.getCustomerTransfers(
                customerId,
                pageable
        );
    }


    @PostMapping("/{transferId}/approve")
    @Operation(
            summary = "Approve transfer",
            description = "Approves a pending transfer and moves it to processing"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transfer approved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Transfer not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Invalid transfer state"
            )
    })
    public TransferResponse approveTransfer(
            @Parameter(
                    description = "Transfer identifier",
                    example = "1"
            )
            @PathVariable Long transferId
    ) {
        return transferService.approveTransfer(transferId);
    }


    @PostMapping("/{transferId}/reject")
    @Operation(
            summary = "Reject transfer",
            description = "Rejects a pending transfer"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transfer rejected successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Transfer not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Invalid transfer state"
            )
    })
    public TransferResponse rejectTransfer(
            @Parameter(
                    description = "Transfer identifier",
                    example = "1"
            )
            @PathVariable Long transferId
    ) {
        return transferService.rejectTransfer(transferId);
    }


    @PostMapping("/{transferId}/reverse")
    @Operation(
            summary = "Reverse transfer",
            description = "Reverses a completed transfer"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transfer reversed successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Transfer not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Transfer cannot be reversed"
            )
    })
    public TransferResponse reverseTransfer(
            @Parameter(
                    description = "Transfer identifier",
                    example = "1"
            )
            @PathVariable Long transferId
    ) {
        return transferService.reverseTransfer(transferId);
    }
}