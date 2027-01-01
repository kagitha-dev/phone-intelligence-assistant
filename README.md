# Phone Intelligence Assistant (LangChain4j)

An AI app in Java that answers questions from 2,000 sample phone reviews.
It is the running example of the book **AI Finally Makes Sense**.

Java 21 · Spring Boot 4.2.1 · LangChain4j 1.25.0 · Ollama (`gemma4:e2b`, `nomic-embed-text`) · Qdrant

## Start it

1. Install [Ollama](https://ollama.com) and get the two models:
   ```
   ollama pull gemma4:e2b
   ollama pull nomic-embed-text
   ```
2. Start Qdrant in Docker:
   ```
   docker run -p 6333:6333 -p 6334:6334 -v qdrant_data:/qdrant/storage qdrant/qdrant
   ```
3. Start the app. On Windows: `.\mvnw.cmd spring-boot:run`. On Mac or Linux: `./mvnw spring-boot:run`

The first start takes a few minutes, because it stores the 2,000 reviews. After that it is quick.

## Try it

Open these in the browser:

| URL | Chapter |
|---|---|
| `http://localhost:8080/ask?userId=ravi&question=Does this phone get hot?` | 47 |
| `http://localhost:8080/ask?userId=ravi&question=How many reviews have a 5-star rating?` | 48 |
| `http://localhost:8080/analyzeReviews?topic=phone heats while gaming` | 44 |
| `http://localhost:8080/advise?question=I play BGMI two hours a day. Should I buy this phone?` | 50 |
| `http://localhost:8080/safe-ask?userId=ravi&question=Does this phone get hot?` | 59, 60 |

To let the model save files (Chapter 49), install Node.js, make a folder, and remove the `#` from
`reports.folder` in `application.properties`. Then ask:
`/ask?userId=ravi&question=Does this phone get hot? Write a short report, and save it as D:/AI/reports/heat.md`

## Which class is in which chapter?

| Chapter | Classes |
|---|---|
| 42, 43 AI Service, Spring Boot | `ReviewAnalyst`, `ReviewController` |
| 44 Java objects | `ReviewSorter`, `ReviewAnswer` |
| 45 Memory | `ChatMemoryConfig` |
| 46, 47 Search, and answer from the reviews | `EmbeddingStoreConfig`, `ReviewSearchService` |
| 48 Tools | `ReviewTools`, `ToolErrorConfig` |
| 49 MCP | `McpConfig` |
| 50 Agent | `BuyingGuide`, `AgentConfig`, `AdviceController` |
| 57 Evaluation | `AnswerChecker`, and the tests |
| 58 Cost | `CostListener` |
| 59, 60 Safety, going live | everything in `safety` |

## Tests

```
./mvnw test          # plain Java tests, no Ollama or Qdrant needed
./mvnw test -Pai     # the 20 questions and the nasty ones, with Ollama and Qdrant running
```

On a laptop, the second one takes some minutes. The score is printed after the 20 questions, and it is also in
`target/score.txt`. A small model will not pass every question, and that is normal.
Look at the score, change one thing, and run it again.

## Before you put it on a real server

This is a project for learning. The user id comes from the URL, `log-requests` writes every question into the log,
and there is no login. Chapter 60 of the book has the full list.

The reviews are sample data. They are not about any real phone or brand.
