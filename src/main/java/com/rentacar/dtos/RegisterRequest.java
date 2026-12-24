package com.rentacar.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "İstifadəçi adı boş ola bilməz")
    private String username;

    @NotBlank(message = "Şifrə boş ola bilməz")
    @Size(min = 8, max = 72, message = "Şifrə ən azı 8 simvol olmalıdır")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
            message = "Şifrədə ən azı bir hərf və bir rəqəm olmalıdır"
    )
    private String password;

    @NotBlank(message = "Ad boş ola bilməz")
    private String firstName;

    @NotBlank(message = "Soyad boş ola bilməz")
    private String lastName;

    @NotBlank(message = "Email boş ola bilməz")
    @Email(message = "Email düzgün formatda deyil")
    private String email;

    @NotBlank(message = "Telefon nömrəsi boş ola bilməz")
    @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Telefon nömrəsi düzgün formatda deyil")
    private String phoneNumber;

    @NotBlank(message = "Sürücülük vəsiqəsi nömrəsi boş ola bilməz")
    private String drivingLicenseNumber;
}
