# Home appliance assistant

![Java 21](https://img.shields.io/badge/Java-21-437291?logo=openjdk&logoColor=white)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)
![Spring AI 2.1.1](https://img.shields.io/badge/Spring_AI-2.1.1-6DB33F?logo=spring&logoColor=white)
![Angular 22.3](https://img.shields.io/badge/Angular-22.3-DD0031?logo=angular&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite&logoColor=white)
![MCP](https://img.shields.io/badge/MCP-1F2328?logo=modelcontextprotocol&logoColor=white)
![Microsoft Foundry](https://img.shields.io/badge/Microsoft_Foundry-0F6CBD)
[![MIT license](https://img.shields.io/badge/License-MIT-FF8F3E)](LICENSE)

Keep your home appliances, their warranties and their PDF manuals in one place, then ask about them in a chat. For each question, an AI agent decides whether to look in your database, in your manuals or in both, and links the manual pages behind its answer.

![Main page: a program dial turns to the example question you point at](docs/home.png)

## Features

**Chat**

- **Picks its own tools:** the database, the manuals, both, or none for a simple hello.
- **Shows its sources:** each link opens the PDF at the right page.
- **Follows the conversation** and answers in the language of the question.
- **Stays honest:** it says when the manuals don't have the answer, asks which appliance you mean when several match, and declines questions about anything else.
- **Easy to start:** example questions to click, and a button for a new conversation.

**Manual search (RAG)**

- **Indexed on upload:** a new manual can be searched right away, and is still there after a restart.
- **Filtered:** a question about one of your appliances only searches its own manuals.
- **HyDE:** the search also uses a short invented passage, written the way a manual would put it.
- **Re-ranking:** a second model sorts the first results again.
- **CRAG:** weak results are dropped, and the agent searches once more before it gives up.
- **Scans refused:** a PDF without real text is rejected with a clear message.

**Appliances**

- **One form** adds an appliance with its purchase date, its warranty, a note and several manuals.
- **Warranty at a glance:** the end date is computed, and a light shows whether it still runs.
- **Notes and manuals:** add and delete dated notes; open, add and remove PDFs.
- **Edit and delete:** deleting an appliance also deletes its notes and manuals.

The interface adapts from a phone to a large screen.

## Screenshots

<table>
  <tr>
    <th width="50%">Chat</th>
    <th width="50%">Manage</th>
  </tr>
  <tr>
    <td><img src="docs/chat.png" alt="Chat tab: an error code explained from the manual, with links to the pages"></td>
    <td><img src="docs/manage.png" alt="Manage tab: the form, and each appliance with its warranty, notes and manuals"></td>
  </tr>
</table>

## How it works

```mermaid
flowchart LR
    ui["ui<br>Angular<br>port 4200"]
    agent["mcp-agent-client<br>chat agent<br>port 8080"]
    tools["mcp-tools-server<br>appliances and notes<br>port 9090"]
    knowledge["mcp-knowledge-server<br>manuals and search<br>port 9091"]
    db[("SQLite")]
    store[("PDFs and<br>vector store")]

    ui -- REST --> agent
    ui -- REST --> tools
    ui -- REST --> knowledge
    agent == MCP ==> tools
    agent == MCP ==> knowledge
    tools --> db
    knowledge --> store
```

The agent contains no SQL and no search code. It discovers its tools when it starts, from two MCP servers (Streamable HTTP):

| Tool | Server | Returns |
|---|---|---|
| `listAppliances` | `mcp-tools-server` | the appliances, with the end of their warranty |
| `readNotes` | `mcp-tools-server` | the notes of one appliance |
| `searchManuals` | `mcp-knowledge-server` | the best extracts of the manuals, with their pages |

A manual goes through these steps:

1. **On upload:** PDF → pages → chunks of 500 tokens → vectors, saved in a file.
2. **On a question:** question and invented passage → 20 closest chunks → re-ranked, best 5 → weak ones dropped.

The chat, embedding and re-ranking models run on Microsoft Foundry. The search settings are in [`application.properties`](mcp-knowledge-server/src/main/resources/application.properties).

## Getting started

You need JDK 21 or later, Maven, Node.js 24.15 or later, and a Microsoft Foundry resource with a chat, an embedding and a re-ranking model.

**1. Configure.** Create a `.env` file at the root of the repository. Git ignores it.

```properties
# Absolute path of an existing folder, for the database, the PDFs and the vector store
DATA_FOLDER=/path/to/data

FOUNDRY_URL=https://<resource>.openai.azure.com/openai/v1
FOUNDRY_KEY=<key>
FOUNDRY_CHAT=gpt-5.4-mini
FOUNDRY_EMBEDDING=text-embedding-3-small
FOUNDRY_RERANK_URL=https://<resource>.services.ai.azure.com/providers/cohere/v2/rerank
FOUNDRY_RERANK=Cohere-rerank-v5-fast
```

**2. Run.** Use one terminal per line, in this order. The agent connects to both servers when it starts, so wait until they are up.

```bash
cd mcp-tools-server && mvn spring-boot:run
cd mcp-knowledge-server && mvn spring-boot:run
cd mcp-agent-client && mvn spring-boot:run
cd ui && npm install && npm start
```

**3. Try it.** Open <http://localhost:4200>, add an appliance and its manual in the Manage tab, then ask about it in the Chat tab.

> [!WARNING]
> The app has no login, and every question uses your Foundry credits. Keep its ports private.

## Limits

- Manuals are PDFs only, up to 30 MB each.
- Conversations are kept in memory: they are lost when the agent restarts.

## License

[MIT](LICENSE)
