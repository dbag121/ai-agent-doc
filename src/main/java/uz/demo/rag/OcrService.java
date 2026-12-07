package uz.demo.rag;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * OCR = turn images/scans into text.
 * Strategy: try the PDF's own text layer first (fast, exact). If a page has almost no text,
 * it is probably a scan, so render it to an image and run Tesseract on it.
 */
@Service
public class OcrService {

    private final ITesseract tesseract = new Tesseract();

    public OcrService(@Value("${ocr.tessdata-path:/usr/share/tesseract-ocr/5/tessdata}") String tessdata,
                      @Value("${ocr.languages:eng+rus}") String languages) {
        tesseract.setDatapath(tessdata);
        tesseract.setLanguage(languages);
    }

    public String extractText(InputStream pdf) throws IOException {
        Map<Integer, String> pages = extractPages(pdf);
        StringBuilder out = new StringBuilder();
        pages.forEach((page, text) ->
                out.append("[page ").append(page).append("]\n").append(text).append("\n\n"));
        return out.toString();
    }

    public Map<Integer, String> extractPages(InputStream pdf) throws IOException {
        try (PDDocument doc = Loader.loadPDF(pdf.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            PDFRenderer renderer = new PDFRenderer(doc);
            Map<Integer, String> pages = new LinkedHashMap<>();

            for (int page = 0; page < doc.getNumberOfPages(); page++) {
                stripper.setStartPage(page + 1);
                stripper.setEndPage(page + 1);
                String text = stripper.getText(doc).trim();

                if (text.length() < 30) { // likely a scanned page -> OCR it
                    BufferedImage image = renderer.renderImageWithDPI(page, 300);
                    try {
                        text = tesseract.doOCR(image);
                    } catch (TesseractException e) {
                        throw new IOException("OCR failed on page " + (page + 1), e);
                    }
                }
                pages.put(page + 1, text);
            }
            return pages;
        }
    }
}
