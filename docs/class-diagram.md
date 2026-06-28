# Class Diagram

Two views below: the batch-import side and the REST/service side. Paste either
block into [mermaid.live](https://mermaid.live) or any Markdown viewer that
renders Mermaid (GitHub does this natively) to get the visual diagram.

## 1. Batch import module

```mermaid
classDiagram
    class FileParser {
        <<interface>>
        +parse(InputStream) ParseOutcome
    }

    class PipeDelimitedTransactionParser {
        +parse(InputStream) ParseOutcome
        -parseLine(String) ParsedTransaction
        -parseAmount(String) BigDecimal
        -parseDate(String) LocalDate
        -parseTime(String) LocalTime
    }

    class TransactionValidator {
        +validate(ParsedTransaction) List~String~
    }

    class ParsedTransaction {
        -String accountNumber
        -BigDecimal trxAmount
        -String description
        -LocalDate trxDate
        -LocalTime trxTime
        -String customerId
    }

    class BatchImportService {
        -FileParser fileParser
        -TransactionValidator validator
        -TransactionRepository repository
        +importFromClasspath() BatchImportResult
        +importFromFile(String) BatchImportResult
        -runImport(InputStream) BatchImportResult
    }

    class TransactionRepository {
        <<interface>>
        +saveAll(List~Transaction~)
        +deleteAllInBatch()
    }

    FileParser <|.. PipeDelimitedTransactionParser : implements
    BatchImportService --> FileParser : uses (Strategy pattern)
    BatchImportService --> TransactionValidator : uses
    BatchImportService --> TransactionRepository : uses
    PipeDelimitedTransactionParser --> ParsedTransaction : produces
```

**Pattern called out:** `FileParser` is the Strategy interface. `BatchImportService`
depends only on the interface, so adding a CSV or JSON parser later means writing
a new `FileParser` implementation - zero changes to `BatchImportService`
(open/closed principle).

## 2. REST / Service / Persistence layers

```mermaid
classDiagram
    class TransactionController {
        +list(Pageable) PagedResponse
        +search(...) PagedResponse
        +getById(Long) TransactionResponse
        +updateDescription(Long, TransactionUpdateRequest) TransactionResponse
    }

    class AuthController {
        +login(LoginRequest) LoginResponse
    }

    class TransactionService {
        <<interface>>
        +list(Pageable) PagedResponse
        +search(...) PagedResponse
        +getById(Long) TransactionResponse
        +updateDescription(Long, TransactionUpdateRequest) TransactionResponse
    }

    class TransactionServiceImpl {
        -TransactionRepository repository
        -TransactionMapper mapper
        +updateDescription(Long, TransactionUpdateRequest) TransactionResponse
    }

    class TransactionRepository {
        <<interface>>
    }

    class TransactionSpecifications {
        <<utility>>
        +hasCustomerId(String) Specification
        +hasAccountNumber(String) Specification
        +descriptionContains(String) Specification
        +combine(...) Specification
    }

    class Transaction {
        -Long id
        -String accountNumber
        -BigDecimal trxAmount
        -String description
        -LocalDate trxDate
        -LocalTime trxTime
        -String customerId
        -Long version
    }

    class TransactionMapper {
        +toResponse(Transaction) TransactionResponse
    }

    class GlobalExceptionHandler {
        +handleNotFound(...) 404
        +handleConflict(...) 409
        +handleValidation(...) 400
        +handleAuth(...) 401
    }

    TransactionController --> TransactionService : uses
    AuthController --> AuthService : uses
    TransactionService <|.. TransactionServiceImpl : implements
    TransactionServiceImpl --> TransactionRepository : uses
    TransactionServiceImpl --> TransactionMapper : uses
    TransactionServiceImpl --> TransactionSpecifications : uses (Specification pattern)
    TransactionRepository --> Transaction : manages
    TransactionController ..> GlobalExceptionHandler : errors routed here
```

**Pattern called out:** `TransactionSpecifications` is the Specification pattern -
it lets `customerId` / `accountNumber` / `description` filters combine in any
mix without a combinatorial explosion of `findByXAndY` repository methods.
