package uz.demo.rag;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IngestionServiceTest {

    private final OcrService ocr = mock(OcrService.class);
    private final VectorStore vectorStore = mock(VectorStore.class);
    private final IngestionService service = new IngestionService(ocr, vectorStore);

    @Test
    void replacesExistingSourceAndPreservesPageMetadataOnChunks() throws Exception {
        when(ocr.extractPages(org.mockito.ArgumentMatchers.any()))
                .thenReturn(Map.of(2, "Payment is due within thirty days of invoice receipt."))
                .thenReturn(Map.of(2, "Payment is due within twenty days of invoice receipt."));

        service.ingest("contract.pdf", new ByteArrayInputStream(new byte[0]));
        int chunks = service.ingest("contract.pdf", new ByteArrayInputStream(new byte[0]));
        assertEquals(1, chunks);

        org.mockito.ArgumentCaptor<List> documents =
                org.mockito.ArgumentCaptor.forClass(List.class);
        verify(vectorStore, org.mockito.Mockito.times(2)).add(documents.capture());
        List<String> oldIds = new ArrayList<>();
        for (Object value : documents.getAllValues().get(0)) {
            Document document = (Document) value;
            oldIds.add(document.getId());
        }
        verify(vectorStore).delete(eq(oldIds));
        Document chunk = (Document) documents.getAllValues().get(1).get(0);
        assertEquals("contract.pdf", chunk.getMetadata().get("source"));
        assertEquals(2, chunk.getMetadata().get("page"));
    }

    @Test
    void doesNotAddDocumentsWhenExtractionReturnsNoText() throws Exception {
        when(ocr.extractPages(org.mockito.ArgumentMatchers.any())).thenReturn(Map.of(1, " "));

        assertThrows(IOException.class,
                () -> service.ingest("empty.pdf", new ByteArrayInputStream(new byte[0])));
        verify(vectorStore, never()).add(anyList());
    }
}
