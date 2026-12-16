# AI Java Developer Agent

An AI-powered Java development assistant built using **Spring Boot, Spring AI, and Ollama**. The agent is designed to understand Java codebases, inspect project files, invoke development tools, and assist with Java code generation.

## 🚀 Project Overview

The AI Java Developer Agent connects a local Large Language Model (LLM) with Java development tools. It uses repository context and tool calling to perform development-related tasks.

The goal is to build an AI assistant that can understand an existing Java project and help developers with common coding activities.

## ✨ Key Features

- **Repository Analysis:** Explore project structure and identify source files.
- **Source Code Reading:** Read and understand existing Java files.
- **AI Tool Calling:** Invoke Java methods through Spring AI tools.
- **Code Generation:** Create new Java source files inside the configured repository.
- **Local LLM Integration:** Run AI models locally using Ollama.
- **Output Validation:** Planned integration with Maven compilation and test execution.

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| AI Framework | Spring AI |
| LLM Runtime | Ollama |
| AI Model | Qwen 2.5 Coder 3B |
| Build Tool | Maven |
| API | REST API |
| IDE | Spring Tool Suite (STS) |

## 🏗️ Architecture

```text
          Developer
              |
              v
        REST Controller
              |
              v
          Agent Service
              |
              v
       Spring AI ChatClient
              |
              v
        Ollama LLM
              |
       Tool Invocation
              |
      +-------+--------+
      |                |
      v                v
Repository Tools   Code Generator
      |                |
      v                v
Read Project       Create Java Files
      |
      v
  Repository Context
```

## 📁 Project Structure

```text
ai-java-developer-agent/
│
├── src/
│   ├── main/
│   │   ├── java/com/agent/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   └── tools/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## ⚙️ Prerequisites

- Java 17 or later
- Maven
- Ollama
- Git
- An IDE such as STS or IntelliJ IDEA

## 🔧 Setup and Installation

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/ai-java-developer-agent.git
cd ai-java-developer-agent
```

### 2. Download the Ollama model

```bash
ollama pull qwen2.5-coder:3b
```

### 3. Start Ollama

```bash
ollama serve
```

### 4. Configure application properties

Update `src/main/resources/application.properties`:

```properties
spring.application.name=ai-java-developer-agent

server.port=8080

spring.ai.ollama.base-url=http://localhost:11434

spring.ai.ollama.chat.options.model=qwen2.5-coder:3b

spring.ai.ollama.chat.options.temperature=0.2

agent.repository.root=YOUR_LOCAL_PROJECT_PATH
```

Replace `YOUR_LOCAL_PROJECT_PATH` with the path of the Java repository you want the agent to analyze.

### 5. Run the application

```bash
mvn spring-boot:run
```

## 📡 API Usage

**Endpoint**

```http
POST http://localhost:8080/api/agent/ask
```

**Request Body**

```json
{
  "question": "Analyze the project structure and explain the main components."
}
```

The agent processes the question, uses repository tools when required, and returns its response.

## 🧪 Example Tasks

```text
1. List all Java files in the repository.

2. Find the User.java file and explain its implementation.

3. Analyze the project structure.

4. Create a new Java entity class.

5. Explain the dependencies between project components.
```

## 🔐 Security Considerations

- Restrict file operations to the configured repository.
- Validate file paths before reading or writing.
- Prevent accidental overwriting of existing files.
- Avoid committing credentials and personal configuration
