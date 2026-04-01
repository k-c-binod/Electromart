package com.electromart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CheckoutDto {

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "\\d{6}", message = "Enter a valid 6-digit pincode")
    private String pincode;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\d{10}", message = "Enter a valid 10-digit phone number")
    private String phone;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    private String notes;
}
