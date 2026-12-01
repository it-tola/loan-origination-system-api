package com.it_tola.loan_origination_system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddressDto {
    private String line1;
    private String city;
    private String province;
    private String postalCode;
    private String country;
}
