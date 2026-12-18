package com.pragma.plazoleta.messaging.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SmsRequestDto(
        @Schema(example = "+573005698325")
        @NotBlank(message = "El número de teléfono es obligatorio")
        @Pattern(regexp = "^\\+?\\d{7,12}$",
                message = "El teléfono debe tener máximo 13 caracteres, solo números y puede iniciar con +")
        String phoneNumber,

        @Schema(example = "Tu pedido está listo. Tu pin para reclamarlo es 482913")
        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 160, message = "El mensaje no puede superar 160 caracteres")
        String message
) {}
