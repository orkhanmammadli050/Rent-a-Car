package com.rentacar.models;

import com.rentacar.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "İstifadəçi adı boş ola bilməz")
    @Column(unique = true)
    private String username;

    @NotBlank(message = "Şifrə boş ola bilməz")
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;
}
