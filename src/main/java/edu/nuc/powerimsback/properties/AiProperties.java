package edu.nuc.powerimsback.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "power-ims.ai")
public class AiProperties {

    private String model = "qwen-plus";

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
