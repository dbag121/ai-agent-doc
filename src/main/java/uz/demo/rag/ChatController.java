package uz.demo.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ChatController {

    private static final String SYSTEM = """
            You are an assistant for a construction company.
            Answer ONLY from the provided document context.
            If the answer is not in the context, say you could not find it.
            Always mention the source file and page when you can.
            """;

    private final ChatClient chat;
    private final VectorStore vectorStore;
    private final IngestionService ingestion;

    public ChatController(ChatModel model, VectorStore vectorStore, IngestionService ingestion) {
        this.ingestion = ingestion;
        this.vectorStore = vectorStore;
        this.chat = ChatClient.builder(model)
                .defaultSystem(SYSTEM)
                .build();
    }

    @PostMapping("/documents")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file is empty");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are supported");
        }
        int chunks = ingestion.ingest(filename, file.getInputStream());
        return Map.of("file", filename, "chunks", chunks);
    }

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question is required");
        }

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .similarityThresholdAll()
                        .build());
        if (documents.isEmpty()) {
            return Map.of("answer", "I could not find it in the uploaded documents.", "sources", List.of());
        }

        String context = documents.stream()
                .map(document -> "[source: " + document.getMetadata().get("source")
                        + ", page: " + document.getMetadata().get("page") + "]\n"
                        + document.getText())
                .collect(Collectors.joining("\n\n"));

        String answer = chat.prompt()
                .user("Document context:\n" + context + "\n\nQuestion:\n" + question)
                .call()
                .content();

        Set<String> sources = new LinkedHashSet<>();
        for (Document document : documents) {
            sources.add(document.getMetadata().get("source") + " (page "
                    + document.getMetadata().get("page") + ")");
        }
        return Map.of("answer", answer, "sources", sources);
    }
}
