package edu.nuc.powerimsback.service.impl;

import edu.nuc.powerimsback.properties.AiProperties;
import edu.nuc.powerimsback.service.AiChatService;
import edu.nuc.powerimsback.vo.AiChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiChatServiceImpl implements AiChatService {

    private final ChatClient chatClient;
    private final AiProperties aiProperties;

    public AiChatServiceImpl(ChatClient chatClient, AiProperties aiProperties) {
        this.chatClient = chatClient;
        this.aiProperties = aiProperties;
    }

    @Override
    public AiChatResponse chat(String message) {
        String content = chatClient.prompt()
            .system("你是电厂智能管理系统的调试助手，请给出简洁、可操作的回答。")
            .user(message)
            .call()
            .content();
        return new AiChatResponse(aiProperties.getModel(), content);
    }
}
