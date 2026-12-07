# Construction Document Q&A

A Java 17 and Spring Boot demo that answers questions about construction PDFs. It extracts PDF text, runs Tesseract OCR on scanned pages, embeds page-level chunks, retrieves relevant passages, and asks an LLM to answer from that context. Each answer includes a separate list of the retrieved document/page references.

The sample contract is synthetic; it contains no real company or customer data. A second page is an image-only scan to demonstrate OCR.

## Architecture

```text
PDF upload -> PDFBox text extraction / Tesseract OCR -> page-aware chunks
           -> OpenAI embeddings -> in-memory vector store
Question -> similarity search (top 5, threshold 0.5) -> OpenAI chat model
         -> answer + retrieved source references
```

The chat model also has a tool for an illustrative concrete-material estimate. A mock ERP endpoint creates purchase requests in a pending-approval state; a separate human action approves or rejects each request.

## Run locally

Requirements: Java 17+, Maven, Tesseract with `eng` and `rus` trained data, and an OpenAI API key.

```powershell
$env:OPENAI_API_KEY = "your-key"
$env:TESSDATA_PATH = "C:\Program Files\Tesseract-OCR\tessdata"
mvn spring-boot:run
```

On Linux, the default tessdata path is `/usr/share/tesseract-ocr/5/tessdata`. You can override it with `TESSDATA_PATH`.

Upload the included sample and ask a question:

```bash
curl -F "file=@docs/sample/contract.pdf" http://localhost:8080/api/documents
curl -H "Content-Type: application/json" \
  -d '{"question":"What is the retainage percentage?"}' \
  http://localhost:8080/api/ask
```

The answer response includes `answer` and `sources`. `sources` lists all retrieved chunks, not a claim that the model used every listed chunk. The prompt asks the model not to duplicate citations in the answer text.

### Other endpoints

- `POST /api/ask` — JSON body: `{"question":"..."}`. Questions can also request an illustrative concrete estimate, e.g. “Estimate the material cost for 120 cubic metres of concrete.”
- `POST /api/erp/purchase-requests` — JSON body: `{"item":"Concrete","quantity":120,"unit":"m3","estimatedUnitPrice":125,"currency":"USD","requestedBy":"site-manager"}`.
- `GET /api/erp/purchase-requests` — list pending, approved, and rejected mock requests.
- `POST /api/erp/purchase-requests/{id}/approve` or `/reject` — JSON body: `{"decidedBy":"reviewer","note":"Reviewed"}`.

## Run with Docker Compose

Set `OPENAI_API_KEY` in the environment, then run:

```bash
docker compose up --build
```

The app is available at `http://localhost:8080`. Compose installs Tesseract and its English/Russian language data in the application image.

## Evaluation and tests

The 20-question synthetic evaluation checks key expected facts with regular expressions against the answer text:

```bash
curl -F "file=@docs/sample/contract.pdf" http://localhost:8080/api/documents
python scripts/evaluate.py
```

The evaluation requires the app to be running with the sample PDF uploaded and makes live OpenAI requests. It reports per-question results and overall accuracy. The answer checks are a lightweight regression signal, not a semantic or human-quality evaluation.

Run the Java tests with:

```bash
mvn test
```

## Known limitations

- The vector store and mock ERP requests are in memory; both are lost when the app restarts.
- The similarity threshold is a starting value and should be calibrated on representative documents and the evaluation set.
- The evaluation uses exact fact-pattern checks and does not measure groundedness, completeness, or citation precision.
- Source references report retrieved chunks, not passages verified as used by the model.
- The concrete price is a configurable demo rate, not a live tender lookup or commercial quote.
- The ERP endpoints are unauthenticated and are for local demonstration only; they are not connected to 1C or another ERP.
- Tesseract OCR quality depends on scan quality and installed language data.

Only use synthetic or public documents in this repository. Do not commit API keys or real company documents.
