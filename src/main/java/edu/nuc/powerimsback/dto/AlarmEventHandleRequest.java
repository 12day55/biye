package edu.nuc.powerimsback.dto;

import jakarta.validation.constraints.NotBlank;

public class AlarmEventHandleRequest {

    @NotBlank(message = "handlerName不能为空")
    private String handlerName;
    @NotBlank(message = "handleNote不能为空")
    private String handleNote;

    public String getHandlerName() { return handlerName; }
    public void setHandlerName(String handlerName) { this.handlerName = handlerName; }
    public String getHandleNote() { return handleNote; }
    public void setHandleNote(String handleNote) { this.handleNote = handleNote; }
}