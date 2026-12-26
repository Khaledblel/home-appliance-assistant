package com.example.knowledge.tools;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.knowledge.rag.Reranker;

@Component
public class KnowledgeTools {

    public record Extract(Long applianceId, String appliance, String file, int page, double relevance, String text) {
    }

    public record Result(boolean sufficient, List<Extract> extracts) {
    }

    private final VectorStore vectorStore;
    private final Reranker reranker;
    private final int candidates;
    private final int topK;
    private final double similarityThreshold;
    private final double relevanceThreshold;

    public KnowledgeTools(VectorStore vectorStore,
                          Reranker reranker,
                          @Value("${rag.candidates}") int candidates,
                          @Value("${rag.top-k}") int topK,
                          @Value("${rag.similarity-threshold}") double similarityThreshold,
                          @Value("${rag.relevance-threshold}") double relevanceThreshold) {
        this.vectorStore = vectorStore;
        this.reranker = reranker;
        this.candidates = candidates;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
        this.relevanceThreshold = relevanceThreshold;
    }

    @McpTool(name = "searchManuals", description = """
            Searches the PDF manuals the user uploaded: how to use, maintenance, faults, error codes, installation.
            Use it whenever the answer must come from a manual. Do not use it for a greeting, a purchase date,
            a registered warranty or a personal note.
            Returns sufficient = false when no extract is relevant enough.
            """)
    public Result searchManuals(
            @McpToolParam(description = "Full question, with the type of appliance and the exact code or symptom", required = true)
            String question,
            @McpToolParam(description = """
                    Two or three sentences a manual could contain to answer the question, written as the manual
                    itself would write them. This text is invented and only helps the search: never present it
                    as an answer.
                    """, required = true)
            String hypotheticalPassage,
            @McpToolParam(description = """
                    Id given by listAppliances when the question is about one of the user's own appliances.
                    Leave it out otherwise: the search then covers every manual.
                    """, required = false)
            Long applianceId) {

        System.out.println("searchManuals : " + question + (applianceId == null ? "" : " (appliance " + applianceId + ")"));
        System.out.println("  HyDE : " + hypotheticalPassage);

        SearchRequest.Builder search = SearchRequest.builder()
            .query(question + "\n" + hypotheticalPassage)
            .topK(candidates)
            .similarityThreshold(similarityThreshold);
        if (applianceId != null) {
            search.filterExpression("applianceId == " + applianceId);
        }

        List<Document> found = vectorStore.similaritySearch(search.build());
        System.out.println("  found : " + pages(found.stream().map(document -> toExtract(document, document.getScore())).toList()));
        if (found.isEmpty()) {
            return new Result(false, List.of());
        }

        List<Extract> reranked = reranker.score(question, found.stream().map(Document::getText).toList(), topK).stream()
            .map(score -> toExtract(found.get(score.index()), score.relevance()))
            .toList();
        System.out.println("  re-ranked : " + pages(reranked));

        List<Extract> kept = reranked.stream()
            .filter(extract -> extract.relevance() >= relevanceThreshold)
            .toList();
        System.out.println("  kept : " + kept.size());
        return new Result(!kept.isEmpty(), kept);
    }

    private Extract toExtract(Document document, double relevance) {
        Map<String, Object> metadata = document.getMetadata();
        return new Extract(((Number) metadata.get("applianceId")).longValue(),
                (String) metadata.get("appliance"),
                (String) metadata.get("file_name"),
                ((Number) metadata.get("page_number")).intValue(),
                relevance,
                document.getText());
    }

    private List<String> pages(List<Extract> extracts) {
        return extracts.stream()
            .map(extract -> "p. %d (%.2f)".formatted(extract.page(), extract.relevance()))
            .toList();
    }
}
