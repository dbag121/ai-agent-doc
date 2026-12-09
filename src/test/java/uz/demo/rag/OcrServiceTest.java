package uz.demo.rag;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OcrServiceTest {

    @Test
    void extractsTextFromSecondEvaluationDocument() throws Exception {
        OcrService ocr = new OcrService("unused", "eng");

        try (InputStream pdf = Files.newInputStream(Path.of("docs/sample/site-safety-addendum.pdf"))) {
            String text = String.join("\n", ocr.extractPages(pdf).values());

            assertTrue(text.contains("east parking lot"));
            assertTrue(text.contains("15 minutes"));
        }
    }
}
