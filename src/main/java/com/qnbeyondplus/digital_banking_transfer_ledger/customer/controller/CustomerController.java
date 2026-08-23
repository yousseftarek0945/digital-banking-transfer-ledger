package com.qnbeyondplus.digital_banking_transfer_ledger.customer.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto.CustomerCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto.CustomerResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
@Tag(
        name = "Customer Management",
        description = "APIs for creating and retrieving customers"
)
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create customer",
            description = """
                    Creates a new customer profile.
                    The request validates customer information
                    such as name, email and required fields.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Customer created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid customer data"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Customer already exists"
            )
    })
    public CustomerResponse createCustomer(
            @Valid
            @RequestBody CustomerCreateRequest request
    ) {
        return customerService.createCustomer(request);
    }


    @GetMapping("/{id}")
    @Operation(
            summary = "Get customer by ID",
            description = "Retrieves customer details using customer identifier"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Customer found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public CustomerResponse getCustomer(
            @Parameter(
                    description = "Customer identifier",
                    example = "1"
            )
            @PathVariable Long id
    ) {
        return customerService.getCustomer(id);
    }
}