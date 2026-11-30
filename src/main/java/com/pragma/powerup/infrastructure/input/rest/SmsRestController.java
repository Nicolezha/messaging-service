package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.application.handler.ISmsHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
public class SmsRestController {

    private final ISmsHandler smsHandler;

    @Operation(summary = "Send an SMS",
            description = "Sends an SMS to the given phone. Used by plaza-service to notify the client. Requires the EMPLOYEE role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "SMS sent", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid phone or message", content = @Content),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not an EMPLOYEE", content = @Content),
            @ApiResponse(responseCode = "503", description = "SMS provider unavailable", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Void> send(@Valid @RequestBody SmsRequestDto smsRequestDto) {
        smsHandler.send(smsRequestDto);
        return ResponseEntity.ok().build();
    }
}
