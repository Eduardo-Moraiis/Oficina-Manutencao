package io.github.eduardomoraiis.motorlog.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record ClienteRequest(@NotBlank(message = "O nome é obrigatório.")
                             @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
                             String nome,

                             @NotBlank(message = "O CPF é obrigatório.")
                             @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos.")
                             @CPF(message = "CPF inválido.")
                             String cpf,

                             @Pattern(regexp = "\\d{10,11}", message = "O telefone deve ter 10 ou 11 dígitos, com DDD.")
                             String telefone,

                             @Email(message = "Email inválido.")
                             @Size(max = 150, message = "O Email deve ter no máximo 150 caracteres.")
                             String email) {
}
