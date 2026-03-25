package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;

public class AiChatRequest {

    @NotBlank(message = "message不能为空")
    private String message;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
