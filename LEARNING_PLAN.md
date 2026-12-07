# 2-Week Learning Plan: RAG + OCR + AI Agents (for a Head of AI / AI Engineer path)

Time: ~1.5-2 hours on weekdays, 3-4 hours on weekends. You already know Java, Spring Boot, REST, GCP and agent basics, so you start ahead.

## Vocabulary to own before any interview
- **LLM**: a language model (Gemini, GPT, Claude) that generates text.
- **Embedding**: a list of numbers representing the meaning of a text. Similar meanings = nearby numbers.
- **Vector store**: a database that finds the nearest embeddings (pgvector, Pinecone, Chroma).
- **Chunking**: splitting documents into pieces before embedding.
- **RAG**: search your documents for the best chunks, add them to the prompt, then let the LLM answer from them. Reduces hallucination, uses private data, needs no retraining.
- **OCR**: turning scans/photos into text (Tesseract, Google Document AI).
- **Fine-tuning vs RAG**: fine-tuning changes the model's behavior/style; RAG gives it fresh facts. Most business problems need RAG first.
- **Agent**: an LLM that decides which tools to call (APIs, DB, search) in a loop.
- **Evaluation**: measuring answer quality (a test set of questions with expected answers).

## Week 1: Learn and build the core
| Day | Do | Output |
|---|---|---|
| 1 | Learn what embeddings and RAG are (Spring AI docs "Retrieval Augmented Generation", plus any 30-min RAG intro video). | Write 5 lines in your own words. |
| 2 | Get the skeleton running (see README). Upload a normal text-based PDF, ask 5 questions. | Working `/api/ask`. |
| 3 | Install Tesseract, upload a *scanned* PDF, confirm OCR works. | Scan answered correctly. |
| 4 | Experiment with chunk size and top-K. Note how answers change. | A short "what I learned" note. |
| 5 | Add source citations (file + page) to answers. | Answers say where they came from. |
| 6-7 | Build 20 test questions with expected answers from your sample documents. Write a script that runs them and counts correct answers. | Your first evaluation. |

## Week 2: Make it portfolio-grade
| Day | Do | Output |
|---|---|---|
| 8 | Replace in-memory store with **pgvector** (Postgres, Docker). | Data survives restarts. |
| 9 | Add a **tool/agent**: e.g. `findTenderItem` and `calculateEstimate` tools the LLM can call. Spring AI "Tool Calling". | Agent answers "estimate cost of 120 m3 concrete". |
| 10 | Add a fake **ERP endpoint** (`/erp/purchase-requests`) and an approval step: AI drafts, human approves. This mirrors 1C integration. | Draft to approve to posted flow. |
| 11 | Add logging, error handling, a Dockerfile, and a `docker-compose.yml`. | One-command start. |
| 12 | Record a 2-minute demo video; write README with architecture diagram. | Public repo. |
| 13 | Write the 3 case studies (see below) and update CV. | Portfolio page / PDF. |
| 14 | Mock interview practice (ask me to run it). | Confidence. |

## Portfolio case-study template (for your 2 internal projects + this demo)
1. **Problem**: who needed what, and why it was hard.
2. **Solution**: architecture in 3-4 sentences (no company secrets).
3. **My role**: what *you* personally built (be precise: backend APIs, validator, context history...).
4. **Tech**: Gemini, Spring AI, GCP, etc.
5. **Result**: only what is true; "matched product owner requirements" is fine, add numbers if you have them.
6. **What I'd improve**: shows leadership thinking (evaluation, monitoring, cost control).

## Leadership material (since the role is *Head* of AI)
Prepare a one-page **90-day AI plan** for a construction company:
- **Days 1-30**: map processes (document flow, QA/QC, procurement, reports); pick 1 quick win; audit data and 1C access.
- **Days 31-60**: pilot a document-search/RAG assistant for one department; define KPIs (time saved, answer accuracy, adoption).
- **Days 61-90**: integrate with 1C, hire/plan the team (ML engineer, data engineer, integrator), set governance (data security, human approval).

## Good free resources
- Spring AI reference docs (RAG, Tool Calling, Vector Stores sections)
- Tesseract and Tess4J GitHub READMEs
- Google Cloud Skills Boost: generative AI learning path (you already know GCP)
- DeepLearning.AI short courses on RAG and agents
