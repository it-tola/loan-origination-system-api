package com.it_tola.loan_origination_system.controllers;

import com.it_tola.loan_origination_system.customeResponse.MultipleResponse;
import com.it_tola.loan_origination_system.dto.LoanProductDto;
import com.it_tola.loan_origination_system.services.LoanProductService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoanProductControllerTest {

    @Test
    void searchReturnsCustomMultipleResponse() {
        LoanProductService service = mock(LoanProductService.class);
        LoanProductDto product = LoanProductDto.builder()
                .code("AUTO")
                .name("Auto Loan")
                .build();
        PageRequest pageable = PageRequest.of(0, 20);
        when(service.search(null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        LoanProductController controller = new LoanProductController(service);
        MultipleResponse<LoanProductDto> response =
                controller.search(null, null, pageable);

        assertEquals(true, response.getSuccess());
        assertEquals(200, response.getStatus());
        assertEquals("Loan products retrieved successfully", response.getMessage());
        assertEquals(List.of(product), response.getContent());
        assertEquals(0, response.getNumber());
        assertEquals(20, response.getSize());
        assertEquals(1, response.getTotalPage());
        assertEquals(1L, response.getTotalElement());
        assertEquals(false, response.getHasNext());
        assertEquals(false, response.getHasPrevious());
    }
}
