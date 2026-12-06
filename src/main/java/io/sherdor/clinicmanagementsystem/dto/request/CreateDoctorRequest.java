package io.sherdor.clinicmanagementsystem.dto.request;

import io.sherdor.clinicmanagementsystem.entity.Doctor;
import io.sherdor.clinicmanagementsystem.entity.Specialty;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateDoctorRequest {
    @NotBlank(message = "First name is required")
    String firstName;

    @NotBlank(message = "Last name is required")
    String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 254)
    String email;

    @Pattern(
            regexp = "\\+?[1-9\\-\\s]{7,15}",
            message = "Invalid phone number format"
    )
    String phone;

    String officeRoom;

    @NotNull(message = "Specialty is required")
    Long specialtyId;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    String password;


    public Doctor toEntity(Specialty specialty) {
        return Doctor.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .officeRoom(officeRoom)
                .specialty(specialty)
                .build();
    }
}
