package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.vo.AiChatResponse;

public interface AiChatService {

    AiChatResponse chat(String message);
}
