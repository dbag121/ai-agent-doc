© 2026 Shohjahon Murodov. All rights reserved. This repository is published for review and evaluation only.

# Construction Document Q&A

[![Java CI](https://github.com/dbag121/ai-agent-doc/actions/workflows/maven.yml/badge.svg)](https://github.com/dbag121/ai-agent-doc/actions/workflows/maven.yml)

A Java 25 and Spring Boot demo that answers questions about construction PDFs. It extracts PDF text, runs Tesseract OCR on scanned pages, embeds page-level chunks, retrieves relevant passages, and asks an LLM to answer from that context. Each answer includes a separate list of the retrieved document/page references.

The sample contract is synthetic; it contains no real company or customer data. A second page is an image-only scan to demonstrate OCR.

## Architecture

![Application architecture](docs/architecture.svg)

The chat model has tools for an illustrative concrete-material estimate and for drafting a purchase request. A draft remains `PENDING_APPROVAL`; approval and rejection are separate human actions and are not exposed as agent tools.

Demo video (2 minutes): add the published competition video URL here.

## Run locally

Requirements: Java 25+, Maven, Tesseract with `eng` and `rus` trained data, and an OpenAI API key.

```powershell
$env:OPENAI_API_KEY = "your-key"
$env:TESSDATA_PATH = "C:\Program Files\Tesseract-OCR\tessdata"
mvn spring-boot:run
```

On Linux, the default tessdata path is `/usr/share/tesseract-ocr/5/tessdata`. You can override it with `TESSDATA_PATH`.

Upload the included sample and ask a question:

```bash
curl -F "file=@docs/sample/contract.pdf" http://localhost:8080/api/documents
curl -F "file=@docs/sample/site-safety-addendum.pdf" http://localhost:8080/api/documents
curl -H "Content-Type: application/json" \
  -d '{"question":"What is the retainage percentage?"}' \
  http://localhost:8080/api/ask
```

The answer response includes `answer` and `sources`. `sources` lists all retrieved chunks, not a claim that the model used every listed chunk. The prompt asks the model not to duplicate citations in the answer text.

### Other endpoints

- `POST /api/ask` — JSON body: `{"question":"..."}`. Questions can also request an illustrative concrete estimate, e.g. “Estimate the material cost for 120 cubic metres of concrete.”
- The agent can call `createPurchaseRequestDraft` when explicitly asked to prepare a purchase request. It returns a pending draft; the agent cannot approve or reject it.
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

The evaluation covers facts from both synthetic PDFs, five intentionally absent facts, and five concrete-estimate tool prompts. Its 34 answer checks use regular expressions, followed by a purchase-request tool-flow check:

```bash
curl -F "file=@docs/sample/contract.pdf" http://localhost:8080/api/documents
curl -F "file=@docs/sample/site-safety-addendum.pdf" http://localhost:8080/api/documents
python scripts/evaluate.py
```

The evaluation requires the app to be running with both sample PDFs uploaded and makes live OpenAI requests. It reports per-question results and overall accuracy, asks the model to create a uniquely named purchase-request draft, then verifies through `GET /api/erp/purchase-requests` that exactly one matching entry is `PENDING_APPROVAL`. The answer checks are a lightweight regression signal, not a semantic or human-quality evaluation.

Run the local evaluator tests with:

```bash
python -m unittest scripts.test_evaluate
```

The retrieval threshold is configurable with `RAG_RETRIEVAL_SIMILARITY_THRESHOLD` (default `0.5`). To compare `0.3`, `0.4`, and `0.5`, restart the app at each value, upload both documents after each restart (the vector store is in memory), and run the complete evaluation:

```powershell
$env:RAG_RETRIEVAL_SIMILARITY_THRESHOLD = "0.3"
mvn spring-boot:run
```

Repeat with `0.4` and `0.5`; record the full evaluation score below and retain the threshold with the best score. These live runs require an OpenAI API key. They were not run in this repository workspace, so no measured score or winning threshold is claimed.

| Evaluation date | Chat model | Similarity threshold | Answer checks | Draft E2E |
| --------------- | ---------- | -------------------: | ------------: | --------- |
| Not run         | `gpt-4o-mini` | `0.3` | Blocked: no OpenAI-enabled app available in workspace | Not run |
| Not run         | `gpt-4o-mini` | `0.4` | Blocked: no OpenAI-enabled app available in workspace | Not run |
| Not run         | `gpt-4o-mini` | `0.5` | Blocked: no OpenAI-enabled app available in workspace | Not run |

Run the Java tests with:

```bash
mvn test
```

GitHub Actions runs this test command on pushes and pull requests.

## Known limitations

- The vector store and mock ERP requests are in memory; both are lost when the app restarts.
- The similarity threshold is a starting value and should be calibrated on representative documents and the evaluation set.
- The evaluation uses exact fact-pattern checks and does not measure groundedness, completeness, or citation precision.
- Uploaded document text is treated as untrusted data by the system prompt and cannot itself authorize a tool call. This reduces, but cannot eliminate, prompt-injection risk.
- Tool calls are logged by tool name; purchase-request logs include the generated request ID and status.
- Source references report retrieved chunks, not passages verified as used by the model.
- The concrete price is a configurable demo rate, not a live tender lookup or commercial quote.
- The ERP endpoints are unauthenticated and are for local demonstration only; they are not connected to 1C or another ERP.
- Tesseract OCR quality depends on scan quality and installed language data.
- The two-minute competition demo video has not yet been published or linked.

Only use synthetic or public documents in this repository. Do not commit API keys or real company documents.
