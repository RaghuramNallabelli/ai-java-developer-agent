
package com.agent.service;

import com.agent.tools.RepositoryReaderTool;

import reactor.core.publisher.Flux;

import com.agent.tools.CodeGeneratorTool;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final ChatClient chatClient;
    private final RepositoryReaderTool repositoryReaderTool;
    private final CodeGeneratorTool codeGeneratorTool;

    public AgentService(
            ChatClient chatClient,
            RepositoryReaderTool repositoryReaderTool,
            CodeGeneratorTool codeGeneratorTool) {

        this.chatClient = chatClient;
        this.repositoryReaderTool = repositoryReaderTool;
        this.codeGeneratorTool = codeGeneratorTool;
    }

    public String askAI(String question) {

        return chatClient.prompt()


.system("""
    You are an AI Java Repository Assistant.
FILE CREATION RULES:

1. When the user requests file creation,
   use the writeFile tool.

2. Generate complete Java source code.

3. Use the exact requested relative path.

4. Never claim a file was created without
   successful writeFile execution.

5. If writeFile returns SUCCESS, report
   the returned path.

6. If writeFile fails, report the actual error.
    """)

                .user(question)

                .tools(codeGeneratorTool, repositoryReaderTool)

                .call()

                .content();
    }
}
