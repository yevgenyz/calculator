# Calculator - Production-Grade Expression Evaluator

A professional, extensible text-based calculator showcasing **multiple parsing algorithms**, clean architecture, dependency injection, and comprehensive testing with interactive Swagger UI.

## ✨ Features

- **📝 Java-like Expression Syntax**: Supports assignments, arithmetic, parentheses
- **🔢 Full Operator Support**: `+`, `-`, `*`, `/`, `++`, `--`, `+=`, `-=`, `*=`, `/=`
- **🎯 Expression Statements**: Supports `++i`, `i++` without assignment
- **🧮 Three Parser Implementations**: Recursive Descent, Pratt (Precedence Climbing), and State Machine
- **🏗️ Clean Architecture**: Interface-based design with proper separation of concerns
- **💉 Dependency Injection**: Google Guice with modular configuration
- **🌐 Web Interface**: Beautiful, responsive web UI with REST API
- **📚 Interactive API Docs**: Swagger UI with complete request/response schemas
- **🐳 Docker Ready**: Complete containerization with Docker Compose
- **✅ Comprehensive Tests**: Unit tests + integration tests with 80%+ coverage
- **☕ Modern Java**: Java 25 with sealed interfaces, records, and pattern matching

## 🚀 Quick Start

### Using Docker (Recommended)

```bash
# Start web server
docker-compose up

# Access the application
# Web UI:      http://localhost:8080
# Swagger UI:  http://localhost:8080/swagger
# OpenAPI:     http://localhost:8080/openapi
```

### Using Gradle

```bash
# Build
./gradlew build

# Run web server
./gradlew runWeb

# Run with file input
./gradlew runSample
# or
java -jar build/libs/calculator-*-all.jar sample_input.txt

# Run interactively
java -jar build/libs/calculator-*-all.jar

# Get current version
./gradlew printVersion
```

> **Note:** The JAR filename includes the version. Use `calculator-*-all.jar` or check version with `./gradlew printVersion`.

## 📋 Requirements

- **Java 25** (for build and runtime)
- **Gradle 9.3+** (wrapper included)
- **Docker** (optional, for containerized deployment)

## 🧮 Multiple Parser Implementations

This project includes **three different parser algorithms** implementing the same `Parser` interface:

### 1. Recursive Descent Parser (Original)
**File:** `RecursiveDescentParser.java` | **~200 lines**

- Traditional top-down parser
- Separate method per precedence level
- Most intuitive for beginners

**Pros:** ✅ Easy to understand | ✅ Direct grammar mapping  
**Cons:** ⚠️ Some duplication | ⚠️ Harder to add operators

### 2. Pratt Parser (Active) ⭐
**File:** `PrattParser.java` | **~180 lines**

- Precedence climbing algorithm
- Precedence map instead of method hierarchy
- Industry standard (V8, Rust, Go)

**Pros:** ✅ Cleaner code | ✅ Easy to extend | ✅ Better abstraction  
**Why Active:** Most maintainable for production use

### 3. State Machine Parser
**File:** `StateMachineParser.java` | **~280 lines**

- Explicit state transitions
- Switch-based control flow
- Excellent for learning/debugging

**Pros:** ✅ Very explicit | ✅ Easy to debug | ✅ Educational  
**Cons:** ⚠️ More code | ⚠️ Complex state management

### Switching Between Parsers

Edit `src/main/java/.../parser/ParserModule.java`:

```java
bind(Parser.class).to(PrattParser.class);              // ← Currently active
// bind(Parser.class).to(RecursiveDescentParser.class);
// bind(Parser.class).to(StateMachineParser.class);
```

All parsers pass the same test suite!

## 🏛️ Architecture

```
CalculatorApplication (Guice Injector)
    ├── Parser Module
    │   ├── PrattParser ⭐
    │   ├── RecursiveDescentParser
    │   └── StateMachineParser
    ├── Operations Module (Multibinder)
    ├── Evaluator Module
    ├── Renderer Module
    └── Web Server (Javalin + Swagger)
```

## 📁 Project Structure

```
src/main/java/org/xyz/taboola/calculator/
├── CalculatorApplication.java
├── CalculatorModule.java
├── parser/
│   ├── PrattParser.java            ⭐ Active
│   ├── RecursiveDescentParser.java
│   ├── StateMachineParser.java
│   ├── Lexer, Token, Expression, Statement
├── operations/
│   └── [8 operations + registry]
├── evaluator/
│   └── [Evaluator + context]
├── renderer/
│   └── [Output formatters]
└── web/
    └── api/ [Controllers + DTOs]

src/test/java/
├── parser/
│   ├── ParserTest.java              # Generic
│   ├── PrattParserTest.java
│   ├── RecursiveDescentParserTest.java
│   └── StateMachineParserTest.java
└── [operation, evaluator, integration tests]
```

## 🔌 API Documentation

**Swagger UI:** http://localhost:8080/swagger  
**OpenAPI Spec:** http://localhost:8080/openapi

### Example Request

```bash
curl -X POST http://localhost:8080/api/calculate \
  -H "Content-Type: application/json" \
  -d '{"expressions": ["i=0", "j=++i", "x=i++5"]}'
  
# Response: {"result":"(i=2,j=1,x=6)", "variables":{"i":2,"j":1,"x":6}}
```

## 💡 Usage Examples

```java
// Basic
x = 5 + 3              // x = 8

// Precedence
x = 2 + 3 * 4          // x = 14

// Parentheses
x = (5 + 3) * 2        // x = 16

// Pre/Post increment
i = 0; j = ++i         // i=1, j=1
i = 0; j = i++         // i=1, j=0

// Compound assignment
x = 10; x += 5         // x = 15

// Expression statements
++i                    // i increments (no assignment)
```

## ✅ Testing

```bash
./gradlew test                        # All tests
./gradlew unitTest                    # Unit only
./gradlew integrationTest             # Integration only

# Test specific parser
./gradlew test --tests PrattParserTest
./gradlew test --tests RecursiveDescentParserTest

# Coverage report
./gradlew jacocoTestReport
# Open: build/reports/jacoco/test/html/index.html
```

**Coverage:** 80%+ (enforced)  
**Tests:** Each parser has its own test suite + shared interface tests

## 🔧 Development

### Adding a New Operation

```java
// 1. Create operation
public class ModuloOperation implements BinaryOperation {
    public String getOperator() { return "%"; }
    public int execute(int l, int r, ReadOnlyEvaluationContext ctx) {
        return l % r;
    }
}

// 2. Register in OperationsModule
binaryBinder.addBinding().to(ModuloOperation.class);
```

### Adding an Operator (Pratt Parser)

```java
// Just update the precedence map!
private static final Map<TokenType, Integer> PRECEDENCE = Map.of(
    TokenType.POWER, 30  // ← Add operator here
);
```

### Creating a New Parser

1. Implement `Parser` interface
2. Add test class derived from ParserTest
3. Register in `ParserModule`
4. All tests should pass!

## 🐳 Docker

```bash
docker-compose up calculator   # Start the web container
docker-compose down            # Stop
```

## 📊 Dependencies

**Core:** Javalin 6.7.0 | Guice 7.0.0 | Jakarta Inject 2.0.1  
**OpenAPI:** javalin-openapi-plugin | javalin-swagger-plugin  
**Testing:** JUnit 5 | AssertJ | Mockito  
**Quality:** JaCoCo 0.8.14 (Java 25 compatible)

## 🎯 Design Patterns

1. **Strategy Pattern** - Multiple parser algorithms
2. **Dependency Injection** - Guice with modules
3. **Multibinder** - Dynamic operation registration
4. **Registry Pattern** - Operation lookup
5. **Sealed Interfaces** - Type-safe AST
6. **Record Classes** - Immutable DTOs
7. **Singleton Pattern** - Managed by Guice
8. **Interface Segregation** - Clean contracts
9. **Controller Pattern** - API endpoints
10. **Immutability** - ReadOnlyEvaluationContext

## 📚 Learning Resources

### Parser Comparison

| Aspect | Recursive | Pratt | State Machine |
|--------|-----------|-------|---------------|
| Lines | ~200 | ~180 | ~280 |
| Complexity | Medium | Low | High |
| Extensibility | Medium | High | Medium |
| Best For | Learning | Production | Debugging |

### Experiments

```bash
# Switch parsers in ParserModule.java
# Run tests - all should pass!
./gradlew test
```

## 🌟 Highlights

- ✅ **Three parsing algorithms** - Compare and learn
- ✅ **Production architecture** - Clean, modular, testable
- ✅ **Modern Java 25** - Sealed interfaces, records
- ✅ **Dependency Injection** - Proper IoC
- ✅ **Interactive API docs** - Swagger UI
- ✅ **80%+ test coverage** - Unit + integration
- ✅ **Docker ready** - Container deployment
- ✅ **SOLID principles** - Design patterns throughout

Perfect for learning parsing algorithms, studying clean architecture, or as a foundation for expression evaluators!

## 📄 License

Demonstration project showcasing production-grade Java development practices.

## 🤝 Contributing

- Follow existing architecture
- Maintain 80%+ coverage
- Test all parser implementations
- Add Swagger annotations for endpoints
- Update README for changes