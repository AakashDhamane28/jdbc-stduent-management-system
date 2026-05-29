package com.sms.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Roll number is required")
    private String rollNumber;

    @Email(message = "Valid email required")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    @NotBlank(message = "Class name is required")
    private String className;

    private String section;
    private LocalDate dateOfBirth;
    private String address;
    private String guardianName;
    private String guardianPhone;
}