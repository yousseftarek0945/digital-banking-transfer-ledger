package com.qnbeyondplus.digital_banking_transfer_ledger.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.repository.BeneficiaryRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.CustomerStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.repository.CustomerRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.repository.DepositRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private BeneficiaryRepository beneficiaryRepository;

    @Autowired
    private DepositRepository depositRepository;

    @Autowired
    private TransferRepository transferRepository;

    @BeforeEach
    void cleanDatabase() {
        transferRepository.deleteAll();
        beneficiaryRepository.deleteAll();
        depositRepository.deleteAll();
        accountRepository.deleteAll();
        customerRepository.deleteAll();
    }

    @Test
    void shouldCreateCustomer() throws Exception {

        String requestBody = """
                {
                    "fullName": "Ahmed Ali",
                    "email": "integration@example.com",
                    "phoneNumber": "01012345678",
                    "password": "Ahmed123!"
                }
                """;

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Ahmed Ali"))
                .andExpect(jsonPath("$.email").value("integration@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("01012345678"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldGetCustomer() throws Exception {

        Customer customer = new Customer();

        customer.setFullName("Mohamed Ali");
        customer.setEmail("get@example.com");
        customer.setPhoneNumber("01112345678");
        customer.setPassword("Mohamed123!");
        customer.setStatus(CustomerStatus.ACTIVE);

        Customer savedCustomer = customerRepository.save(customer);

        mockMvc.perform(get("/customers/" + savedCustomer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedCustomer.getId()))
                .andExpect(jsonPath("$.fullName").value("Mohamed Ali"))
                .andExpect(jsonPath("$.email").value("get@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("01112345678"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
}