package com.example.knowledge.rag;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class Reranker {

    public record Score(int index, @JsonProperty("relevance_score") double relevance) {
    }

    private record Response(List<Score> results) {
    }

    private final RestClient http;
    private final String model;

    public Reranker(@Value("${rag.rerank.url}") String url,
                    @Value("${rag.rerank.model}") String model,
                    @Value("${spring.ai.openai.api-key}") String key) {
        // Foundry refuses a body without Content-Length, which bufferContent adds, and it cuts idle
        // connections, which the simple client doesn't use again
        this.http = RestClient.builder()
            .requestFactory(new SimpleClientHttpRequestFactory())
            .baseUrl(url)
            .defaultHeaders(h -> h.setBearerAuth(key))
            .bufferContent((uri, method) -> true)
            .build();
        this.model = model;
    }

    public List<Score> score(String question, List<String> texts, int keep) {
        return http.post()
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("model", model, "query", question, "documents", texts, "top_n", keep))
            .retrieve()
            .body(Response.class)
            .results();
    }
}
