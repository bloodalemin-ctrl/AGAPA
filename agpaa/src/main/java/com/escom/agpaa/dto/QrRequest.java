package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Token leído del código QR de la cita. */
public record QrRequest(
        @Schema(example = "AGPAA-CITA-2-DOC-2-2026-12-08") @JsonProperty("token_qr") @NotBlank String tokenQr) {}
