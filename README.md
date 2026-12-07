# Construction Document Q&A (OCR + RAG)

Upload construction documents (contracts, specs, tenders, including scanned PDFs) and ask questions in natural language. Answers come only from your documents.

## How it works
```
PDF -> text layer or OCR (Tesseract) -> chunks -> embeddings -> vector store
Question -> find best chunks -> LLM answers using only those chunks
```
Stack: Java 17, Spring Boot, Spring AI (RAG advisor), Tess4J (OCR), PDFBox.

## Run
1. Install Java 17+, Maven, and Tesseract (with `eng` and `rus` language data).
2. `export OPENAI_API_KEY=...` (or switch to the Vertex AI Gemini starter).
3. Check `ocr.tessdata-path` in `src/main/resources/application.yml` for your OS.
4. `mvn spring-boot:run`

```bash
curl -F "file=@docs/sample/contract.pdf" http://localhost:8080/api/documents
curl -H "Content-Type: application/json" \
     -d '{"question":"What is the payment term in the contract?"}' \
     http://localhost:8080/api/ask
```

## Roadmap (next steps)
- [ ] pgvector instead of in-memory store
- [ ] Source citations (file + page) in answers
- [ ] Evaluation set (20 questions) and accuracy report
- [ ] Tool calling: cost-estimate and tender-item tools
- [ ] Mock ERP (1C-style) endpoint with human approval step
- [ ] Docker Compose

## Notes
- Do not commit API keys or real company documents.
- Use only sample or public documents in this repo.
