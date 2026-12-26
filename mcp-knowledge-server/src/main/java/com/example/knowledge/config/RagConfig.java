package com.example.knowledge.config;

import java.io.File;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagConfig {

    // Vector Store in memory, reloaded from its JSON file when there is one
    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel, @Value("${rag.folder}/vector-store.json") File saved) {
        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        if (saved.exists()) {
            vectorStore.load(saved);
        }
        return vectorStore;
    }
}
