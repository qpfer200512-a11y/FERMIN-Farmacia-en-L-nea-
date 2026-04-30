package com.delivery.farmacia.application.dto.command;

import jakarta.validation.constraints.NotBlank;

public class VerifyMfaCommand {

    @NotBlank(message = "mfaToken es obligatorio")
    private String mfaToken;

    @NotBlank(message = "code es obligatorio")
    private String code;

    public String getMfaToken() {
        return mfaToken;
    }

    public void setMfaToken(String mfaToken) {
        this.mfaToken = mfaToken;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}

