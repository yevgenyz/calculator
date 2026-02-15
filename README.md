# Calculator - Production-Grade Expression Evaluator

A professional, extensible text-based calculator with clean architecture, comprehensive testing, and web interface.

## ✨ Features

- **📝 Java-like Expression Syntax**: Supports assignments, arithmetic, parentheses
- **🔢 Full Operator Support**: `+`, `-`, `*`, `/`, `++`, `--`, `+=`, `-=`, `*=`, `/=`
- **🎯 Expression Statements**: Supports `++i`, `i++` without assignment
- **🏗️ Extensible Architecture**: Clean separation of concerns with plugin-like operation system
- **🌐 Web Interface**: Beautiful, responsive web UI with REST API
- **🐳 Docker Ready**: Complete containerization with Docker Compose
- **✅ Comprehensive Tests**: Unit tests for each component + E2E integration tests
- **☕ Modern Java**: Uses Java 25 with latest language features

## 🚀 Quick Start

### Using Docker (Recommended)

```bash
# Start web server
docker-compose up

# Access at http://localhost:8080
```

### Using Gradle

```bash
# Build
./gradlew build

# Run web server
./gradlew runWeb
# Access at http://localhost:8080

# Run with file input
./gradlew runSample
# or
java -jar build/libs/calculator-1.0.0.jar sample_input.txt

# Run interactively
java -jar build/libs/calculator-1.0.0.jar
```

## 📋 Requirements

- **Java 25** (for build and runtime)
- **Gradle 9.3+** (wrapper included)
- **Docker** (optional, for containerized deployment)

## 🏛️ Architecture

```
┌─────────────────────────────────────────────┐
│           CalculatorApplication             │
│         (Main Entry Point)                  │
└──────────┬──────────────────────────────────┘
           │
    ┌──────┴──────┬──────────┬─────────────┐
    │             │          │             │
┌───▼──────┐  ┌───▼────┐  ┌──▼───────┐  ┌──▼────────┐
│  Parser  │  │ Evalua │  │ Renderer │  │    Web    │
│          │  │  tor   │  │          │  │  Server   │
│          │  │        │  │          │  │           │
│ Lexer    │  │        │  │          │  │ Javalin   │
│ Parser   │  │        │  │          │  │ REST API  │
└───┬──────┘  └───┬────┘  └──────────┘  └───────────┘
    │             │
    │         ┌───▼──────────────┐
    │         │ OperationRegistry│
    │         │                  │
    │         │ ┌──────────────┐ │
    │         │ │ Binary Ops   │ │
    │         │ │  +, -, *, /  │ │
    │         │ └──────────────┘ │
    │         │ ┌──────────────┐ │
    │         │ │ Unary Ops    │ │
    │         │ │ ++, --, etc. │ │
    │         │ └──────────────┘ │
    │         └──────────────────┘
    │
┌───▼──────────────┐
│  Domain Models   │
│                  │
│  Statement       │
│  Expression      │
│  Token           │
└──────────────────┘
```

### Components

1. **Parser Package** (`com.calculator.parser`)
   - `Lexer`: Tokenizes input text
   - `Parser`: Builds AST from tokens
   - `Token`: Lexical token representation
   - `Statement`: Assignment or expression statement
   - `Expression`: Expression tree nodes

2. **Operations Package** (`com.calculator.operations`)
   - `Operation`: Base interface for all operations
   - `BinaryOperation`: Interface for binary ops (+, -, *, /)
   - `UnaryOperation`: Interface for unary ops (++, --)
   - `OperationRegistry`: Plugin system for operations
   - Specific operation classes (extensible!)

3. **Evaluator Package** (`com.calculator.evaluator`)
   - `Evaluator`: Evaluates parsed statements
   - `EvaluationContext`: Maintains variable state

4. **Renderer Package** (`com.calculator.renderer`)
   - `OutputRenderer`: Formats results

5. **Web Package** (`com.calculator.web`)
   - `WebServer`: Javalin-based REST API and UI

## 🔧 Building & Running

### Build Commands

```bash
# Clean build
./gradlew clean build

# Run tests
./gradlew test

# Run only unit tests
./gradlew unitTest

# Run only integration tests
./gradlew integrationTest

# Create fat JAR
./gradlew shadowJar
```

### Run Modes

**CLI Mode - File Input:**
```bash
java -jar build/libs/calculator-1.0.0.jar input.txt
```

**CLI Mode - Interactive:**
```bash
java -jar build/libs/calculator-1.0.0.jar
# Enter expressions, empty line to finish
```

**Web Server Mode:**
```bash
java -jar build/libs/calculator-1.0.0.jar --web
# Server starts on http://localhost:8080
```

**Using Gradle Tasks:**
```bash
./gradlew runSample  # Run with sample_input.txt
./gradlew runWeb     # Start web server
```

## 🐳 Docker

### Build Image

```bash
docker build -t calculator:latest .
```

### Run Modes

**Web Server (default):**
```bash
docker run -p 8080:8080 calculator:latest
```

**CLI Mode:**
```bash
docker run calculator:latest java -jar calculator.jar sample_input.txt
```

**Interactive Mode:**
```bash
docker run -it calculator:latest java -jar calculator.jar
```

**Using Docker Compose:**
```bash
# Web server
docker-compose up

# CLI mode
docker-compose --profile cli up calculator-cli
```

## 🌐 Web API

### Start Server

```bash
./gradlew runWeb
# or
java -jar build/libs/calculator-1.0.0.jar --web
```

### Endpoints

**POST `/api/calculate`**

Evaluate expressions and return results.

Request:
```json
{
  "expressions": [
    "i = 0",
    "j = ++i",
    "x = i++ + 5"
  ]
}
```

Response:
```json
{
  "result": "(i=2,j=1,x=6)",
  "variables": {
    "i": 2,
    "j": 1,
    "x": 6
  }
}
```

**GET `/api/health`**

Health check endpoint.

Response:
```json
{
  "status": "ok"
}
```

**GET `/`**

Web UI interface for interactive calculations.

## 📖 Syntax Guide

### Assignments
```java
x = 5                    // Simple assignment
y = x + 3                // Using variables
```

### Arithmetic
```java
a = 10 + 5               // Addition
b = 20 - 8               // Subtraction
c = 4 * 3                // Multiplication
d = 20 / 4               // Division
```

### Precedence
```java
x = 2 + 3 * 4            // Result: 14 (multiplication first)
y = (2 + 3) * 4          // Result: 20 (parentheses first)
```

### Pre/Post Increment
```java
i = 0
++i                      // Expression statement: i becomes 1
j = ++i                  // Pre-increment: i=2, j=2
k = i++                  // Post-increment: k=2, i=3
```

### Pre/Post Decrement
```java
i = 10
--i                      // Expression statement: i becomes 9
j = --i                  // Pre-decrement: i=8, j=8
k = i--                  // Post-decrement: k=8, i=7
```

### Compound Assignment
```java
x = 10
x += 5                   // x = x + 5 → 15
x -= 3                   // x = x - 3 → 12
x *= 2                   // x = x * 2 → 24
x /= 4                   // x = x / 4 → 6
```

## ✅ Testing

### Test Structure

```
src/test/java/com/calculator/
├── parser/
│   ├── LexerTest.java          # Tokenization tests
│   └── ParserTest.java         # Parsing tests
├── operations/
│   └── OperationsTest.java     # Operation tests
├── evaluator/
│   └── EvaluatorTest.java      # Evaluation tests
├── renderer/
│   └── OutputRendererTest.java # Rendering tests
└── integration/
    └── IntegrationTest.java    # E2E tests
```

### Running Tests

```bash
# All tests
./gradlew test

# Unit tests only
./gradlew unitTest

# Integration tests only
./gradlew integrationTest

# With detailed output
./gradlew test --info

# Generate coverage report
./gradlew jacocoTestReport
```

### Test Coverage

- **Parser**: Lexer tokenization, syntax parsing, error handling
- **Operations**: All binary and unary operations, registry
- **Evaluator**: Expression evaluation, statement execution
- **Renderer**: Output formatting
- **Integration**: Complete workflows, requirements validation

## 🔌 Extensibility

### Adding New Operations

1. Implement the operation interface:

   ```java
   public class ModuloOperation implements BinaryOperation {
       @Override
       public String getOperator() {
           return "%";
       }
       
       @Override
       public int execute(int left, int right, EvaluationContext context) {
           return left % right;
       }
   }
   ```

2. Register in `OperationRegistry`:

   ```java
   registry.registerBinary(new ModuloOperation());
   ```

3. Update lexer for new tokens (if needed)
4. Write tests

That's it! The architecture handles the rest.

## 📝 Example Usage

### Requirements Example

Input (`sample_input.txt`):
```
i = 0
j = ++i
x = i++ + 5
y = (5 + 3) * 10
i += y
```

Output:
```
(i=82,j=1,x=6,y=80)
```

### Verification

```bash
./gradlew runSample
# Output: (i=82,j=1,x=6,y=80)
```

### Step-by-Step Execution

1. `i = 0` → i=0
2. `j = ++i` → i=1 (pre-inc), j=1
3. `x = i++ + 5` → x=6 (1+5), i=2 (post-inc)
4. `y = (5 + 3) * 10` → y=80
5. `i += y` → i=82 (2+80)

## 🎯 Design Decisions

### Why Sealed Interfaces?
- Type safety with exhaustive pattern matching
- Clear domain model
- Compiler-verified completeness

### Why Separate Operation Classes?
- **Single Responsibility**: Each operation is independent
- **Open/Closed Principle**: Add operations without modifying core
- **Testability**: Unit test each operation in isolation
- **Extensibility**: Plugin-like architecture

### Why Separate Parser/Evaluator/Renderer?
- **Separation of Concerns**: Each phase has one job
- **Testability**: Test each component independently
- **Flexibility**: Easy to swap implementations
- **Clarity**: Clean mental model

## 🔐 Production Considerations

✅ **Implemented:**
- Clean architecture with separation of concerns
- Comprehensive test coverage
- Error handling throughout
- Docker containerization
- Health check endpoint
- Graceful shutdown support

🔄 **Future Enhancements:**
- Rate limiting on API
- Authentication/authorization
- Metrics and monitoring
- Floating-point numbers
- Variable scoping (functions)
- Custom functions

## 📄 License

This is a coding exercise solution. Use as reference or starting point for your own projects.

## 🤝 Contributing

This is an exercise solution, but the architecture demonstrates:
- Clean code principles
- SOLID principles
- Test-driven development
- Domain-driven design
- Production-ready patterns

Feel free to use as a reference for building extensible calculator systems!

## 📚 Key Technologies

- **Java 25**: Sealed interfaces, records, pattern matching
- **Gradle 9.3.1**: Build automation with shadow plugin
- **Javalin 6.x**: Lightweight web framework
- **JUnit 5**: Testing framework with tags
- **AssertJ**: Fluent assertions
- **Docker**: Containerization
