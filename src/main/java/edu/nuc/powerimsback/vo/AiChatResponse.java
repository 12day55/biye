package edu.nuc.powerimsback.vo;

public class AiChatResponse {

    private String model;
    private String content;

    public AiChatResponse() {
    }

    public AiChatResponse(String model, String content) {
        this.model = model;
        this.content = content;
    }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
