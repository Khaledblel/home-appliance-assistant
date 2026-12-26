package com.example.agent.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    public record Question(String conversationId, String message) {
    }

    public record Source(Long applianceId, String appliance, String file, int page) {
    }

    public record Answer(String text, List<Source> sources) {
    }

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder,
                          SyncMcpToolCallbackProvider mcpTools,
                          ChatMemory chatMemory) {

        // tools/list on both servers at startup
        System.out.println("Tools found : " + Arrays.stream(mcpTools.getToolCallbacks())
            .map(tool -> tool.getToolDefinition().name())
            .toList());

        this.chatClient = builder
            .defaultSystem("""
                You are the user's home appliance assistant. Today is {date}.
                You have two families of remote tools:
                1. The APPLIANCES tools (listAppliances, readNotes): the user's registered appliances,
                   purchase dates, warranties, and the notes the user wrote.
                2. The MANUALS tool (searchManuals): how to use, maintenance, faults and error codes.

                Rules:
                - For a greeting, thanks or a question about your role, answer directly without a tool.
                - If the question needs several pieces of information, call several tools before you answer.
                - When the user talks about their own appliance ("my", a brand, a model), call listAppliances
                  first, then pass its id to readNotes or searchManuals. If several appliances match, never
                  choose one yourself: ask which one before any search.
                - If the question has nothing to do with home appliances, refuse politely in one sentence,
                  without a tool.
                - Every fact comes from a tool result, never from what you know. The same error code means
                  different things from one brand to another.
                - When the extracts come from several appliances, say which one you are talking about.
                - If searchManuals returns sufficient = false, rephrase the question once and call it again.
                  If it is still false, say that the manuals don't answer this question.
                - If no tool gives the answer, say so and suggest adding the right manual in the Manage tab.
                - If a tool fails, say that the service isn't responding.

                Your answer:
                - text: in the language of the question, short, simple sentences, numbered steps if they help,
                  no Markdown. Repeat the manual's safety instructions when they concern the problem.
                - sources: only the searchManuals extracts you used, with applianceId, appliance, file and
                  page copied as they are. Empty list when no manual was used: a note or a warranty has no source.
                """)
            // Tools of BOTH MCP servers
            .defaultTools(mcpTools)
            // Without strict, the model sometimes never stops writing the arguments of a tool
            .defaultOptions(OpenAiChatOptions.builder().strict(true))
            .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
            .build();
    }

    @PostMapping("/ask")
    public Answer ask(@RequestBody Question question) {
        return this.chatClient.prompt()
            .system(s -> s.param("date", LocalDate.now()))
            .user(question.message())
            .advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, question.conversationId()))
            .call()
            .entity(Answer.class, options -> options.useProviderStructuredOutput());
    }
}
