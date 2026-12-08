package uz.demo.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ingestion = the "R" preparation in RAG:
 * file -> text (OCR) -> chunks -> embeddings -> vector store.
 * Chunking matters: small enough to be specific, large enough to keep meaning.
 */
@Service
public class IngestionService {

    private final OcrService ocr;
    private final VectorStore vectorStore;
    private final TokenTextSplitter splitter = new TokenTextSplitter();
    private final Map<String, List<String>> chunkIdsBySource = new HashMap<>();

    public IngestionService(OcrService ocr, VectorStore vectorStore) {
        this.ocr = ocr;
        this.vectorStore = vectorStore;
    }

    public synchronized int ingest(String filename, InputStream pdf) throws IOException {
        List<Document> chunks = new ArrayList<>();
        for (Map.Entry<Integer, String> page : ocr.extractPages(pdf).entrySet()) {
            if (page.getValue().isBlank()) {
                continue;
            }
            Document pageDocument = new Document(
                    page.getValue(),
                    Map.of("source", filename, "page", page.getKey()));
            chunks.addAll(splitter.apply(List.of(pageDocument)));
        }
        if (chunks.isEmpty()) {
            throw new IOException("The PDF contains no extractable text");
        }
        vectorStore.add(chunks);
        List<String> previousIds = chunkIdsBySource.get(filename);
        if (previousIds != null) {
            try {
                vectorStore.delete(previousIds);
            } catch (RuntimeException exception) {
                try {
                    vectorStore.delete(chunks.stream().map(Document::getId).toList());
                } catch (RuntimeException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
                throw exception;
            }
        }
        chunkIdsBySource.put(filename, chunks.stream().map(Document::getId).toList());
        return chunks.size();
    }
}
