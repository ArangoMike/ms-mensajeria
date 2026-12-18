package com.pragma.plazoleta.messaging.infrastructure.input.rest;

import com.pragma.plazoleta.messaging.application.dto.request.SmsRequestDto;
import com.pragma.plazoleta.messaging.application.handler.ISmsHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sms")
@RequiredArgsConstructor
@Tag(name = "SMS", description = "Envío de mensajes de texto")
public class SmsRestController {

    private final ISmsHandler smsHandler;

    @Operation(summary = "Enviar un SMS",
            description = "Solo un EMPLEADO. Lo invoca Plazoleta (reenviando el token del empleado) para "
                    + "avisar al cliente que su pedido está listo. El proveedor (SNS o log) se elige por "
                    + "configuración.")
    @ApiResponse(responseCode = "204", description = "SMS enviado", content = @Content)
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es empleado", content = @Content)
    @ApiResponse(responseCode = "503", description = "El proveedor de SMS no pudo enviar el mensaje",
            content = @Content)
    @PostMapping
    public ResponseEntity<Void> sendSms(@Valid @RequestBody SmsRequestDto requestDto) {
        smsHandler.sendSms(requestDto);
        return ResponseEntity.noContent().build();
    }
}
