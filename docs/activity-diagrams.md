# Activity Diagrams

## 1. Batch import flow

```mermaid
flowchart TD
    A[Start: POST /api/v1/batch/import] --> B[Open dataSource.txt]
    B --> C[Read line by line]
    C --> D{First line?}
    D -- Yes --> E[Skip header row]
    E --> C
    D -- No --> F{Line blank?}
    F -- Yes --> C
    F -- No --> G[Split by pipe delimiter]
    G --> H{6 fields and<br/>each field valid format?}
    H -- No --> I[Record as ParseFailure<br/>with line number + reason]
    I --> C
    H -- Yes --> J[Build ParsedTransaction]
    J --> K[Run TransactionValidator<br/>business rules]
    K --> L{Valid?}
    L -- No --> M[Record as skipped<br/>with reason]
    M --> C
    L -- Yes --> N[Add to toSave list]
    N --> C
    C --> O{More lines?}
    O -- Yes --> C
    O -- No --> P[deleteAllInBatch<br/>idempotent reload]
    P --> Q[saveAll in batches of 500]
    Q --> R[Build BatchImportResult:<br/>read / inserted / skipped / reasons]
    R --> S[Return 200 OK with summary]
```

## 2. Update-with-concurrency-check flow (the 409 path)

```mermaid
flowchart TD
    A[User A: GET /transactions/5] --> B[Returns description + version=0]
    A2[User B: GET /transactions/5<br/>at roughly the same time] --> B2[Also returns version=0]

    B --> C[User A edits description<br/>in the UI]
    B2 --> C2[User B edits description<br/>in the UI]

    C --> D[User A: PUT /transactions/5<br/>body: description, version=0]
    D --> E[Service loads entity,<br/>sets version=0, saveAndFlush]
    E --> F{DB row version<br/>still 0?}
    F -- Yes --> G[UPDATE succeeds<br/>version becomes 1]
    G --> H[200 OK returned to User A<br/>with new version=1]

    C2 --> I[User B: PUT /transactions/5<br/>body: description, version=0]
    I --> J[Service loads entity,<br/>sets version=0, saveAndFlush]
    J --> K{DB row version<br/>still 0?}
    K -- "No - it's now 1" --> L[Hibernate: 0 rows matched<br/>OptimisticLockingFailureException]
    L --> M[GlobalExceptionHandler catches it]
    M --> N[409 Conflict returned to User B:<br/>"modified by another user, please refresh"]
    N --> O[Frontend EditDescriptionModal<br/>shows the friendly conflict message]
```

**Why this matters for the demo:** Both GETs happen before either PUT, so both
users genuinely believe they're editing version 0. Whoever's PUT reaches the
database first wins; the second PUT is the one that gets the 409. This is
exactly the two-browser-tabs demo described in the implementation plan.
