# Online Shop — Software Design Principles (Phase 2)

A modular, SOLID-compliant, layered in-memory online shop written in **Java 17** (**Maven**) with an interactive terminal CLI, complete UML architectural documentation, and a team Git/GitHub workflow. Developed for the **Software Design Principles** course at Amirkabir University of Technology (AUT).

---

## Team Members

| Member | Student ID | Branch | Primary Responsibilities |
|---|---|---|---|
| **Mani Mazaheri** (مانی مظاهری) | `40313434` | `member-1` | SOLID refactoring (`repository`, `service.port`, `Strategy`/`Specification`, `ShopContext`), `README.md`, Code Review |
| **Bahar Bagheri** (بهار باقری) | `40313408` | `member-2` | CLI ISP/SRP/LSP refactoring (`ConsoleReader`/`ConsoleWriter`, `CatalogView`/`OrderView`/`AccountView`, menus), UML Design Document (`HTML`/`PDF`), Code Review |

---

## Key Features (36 User Stories)

- **Authentication & Account Recovery:** Sign up and sign in via email or Iranian mobile number, SHA-256 password hashing (`PasswordEncoder`), password recovery, and profile editing.
- **Address Management:** Add, edit, delete, and set a default shipping address (`AddressService`).
- **Product Catalog:** Browse active products, view product details, search by keyword, multi-criteria filtering (`ProductFilterSpecFactory`: category, price range, brand, rating range, in-stock), and extensible sorting (`SortStrategyRegistry`: cheapest, most expensive, newest, most popular, highest rated).
- **Shopping Cart:** Add items, update quantities with stock checks, remove items, and clear the cart.
- **Checkout & Simulated Payment:** Place orders from the cart, choose a shipping address, simulate payment success/failure (`SimulatedPaymentGateway`), retry failed payments, and enforce transaction idempotency (`TransactionRepository`).
- **Verified-Purchase Reviews & Ratings:** Write text reviews and submit/update 1–5 star ratings only for purchased products (`PurchaseVerifier`).
- **Admin Panel:** Create, edit, and deactivate products; inspect and adjust inventory with stock-change audit history (`StockChange`); view and filter all customer orders.

---

## Project Structure

```text
online-shop/
├── .gitignore
├── pom.xml
├── README.md
├── docs/
│   ├── Phase2-Design-Document-Editable.html   # Editable A4-landscape HTML design & UML diagram source
│   └── Phase2-Design-Document.pdf             # Final 11-page Phase 2 design document
└── src/main/java/org/example/
    ├── Main.java                              # Application entry point & UTF-8 console bootstrap
    ├── model/                                 # Pure domain core: entities, value objects, enums, exceptions (zero outward deps)
    ├── repository/                            # Repository interfaces (SRP + DIP)
    │   └── memory/                            # In-memory repository implementations (LSP)
    ├── service/                               # Application services & Composition Root (ShopContext, DataSeeder)
    │   ├── port/                              # Segregated service port interfaces (ISP + DIP)
    │   ├── security/                          # PasswordEncoder implementation (Sha256PasswordEncoder)
    │   ├── strategy/                          # ProductSortStrategy & ProductSpecification (OCP)
    │   └── gateway/                           # PaymentGateway & GatewaySimulationControl (LSP + ISP)
    └── cli/                                   # Terminal UI: ConsoleReader/Writer, focused views & menus
```

### Layered Dependency Rule
```text
cli ──▶ service.port / service ──▶ repository ──▶ model (pure domain, zero dependencies)
```
`ShopContext` acts as the central **Composition Root**, wiring `InMemory*Repository` implementations, `SortStrategyRegistry`, `ProductFilterSpecFactory`, `Sha256PasswordEncoder`, and `SimulatedPaymentGateway` into services and injecting only narrow ports into CLI menus.

---

## SOLID Refactoring Highlights

- **SRP (Single Responsibility):** Separated persistence into `repository/*` (`InMemory*Repository`), extracted `AddressService` from `UserService`, extracted `OrderFulfillmentService` from `PaymentService`, and split `ConsoleView` into `CatalogView`, `OrderView`, and `AccountView`.
- **OCP (Open/Closed):** Replaced hardcoded sort `switch` with `ProductSortStrategy` + `SortStrategyRegistry`, replaced hardcoded filter predicates with composable `ProductSpecification` + `ProductFilterSpecFactory`, and abstracted hashing behind `PasswordEncoder`.
- **LSP (Liskov Substitution):** Decoupled `GatewaySimulationControl` from `PaymentGateway` so any real gateway implementation can replace `SimulatedPaymentGateway` without breaking `OrderMenu` or `PaymentService`; added `CliApplication.start()` to preserve the `Menu.run()` contract.
- **ISP (Interface Segregation):** Removed `ShopContext` injection from all CLI menus; split `SessionContext` (`SessionReader` / `SessionManager`), `ConsoleIo` (`ConsoleReader` / `ConsoleWriter`), `ProductService` (`ProductCatalogReader` / `ProductAdminOperations`), and introduced narrow ports (`CategoryReader`, `PurchaseVerifier`, `InventoryRecorder`, `CartClearer`, `OrderFulfillmentHandler`).
- **DIP (Dependency Inversion):** High-level services and CLI components depend on abstractions via constructor injection rather than concrete implementations.

---

## Prerequisites & How to Run

### Prerequisites
- **Java JDK 17 or higher** (`java -version`)
- **Maven 3.8+** *(optional if running from IntelliJ IDEA or compiling directly with `javac`)*

### Option 1: Run `Main` in IntelliJ IDEA (Easiest)
1. Open IntelliJ IDEA and select **Open** -> choose `pom.xml` (open as a Maven project).
2. Ensure **Project SDK** is set to **JDK 17+** (`File -> Project Structure -> Project`).
3. Open `src/main/java/org/example/Main.java` and click the green **Run** button next to `main(String[] args)`.
4. Interact with the shop directly in IntelliJ's **Run** console.

### Option 2: Build & Run Executable JAR with Maven
```bash
mvn clean package
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

### Option 3: Compile & Run Directly via `Main` (Maven `compile` or `javac`)
Using Maven without packaging a JAR:
```bash
mvn compile
java -cp target/classes org.example.Main
```

Or without Maven using `javac` directly:

**Windows (PowerShell):**
```powershell
mkdir out -Force | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $files
java -cp out org.example.Main
```

**macOS / Linux (`bash` / `zsh`):**
```bash
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out org.example.Main
```

---

## Demo Accounts & Seeded Data

On startup, `DataSeeder` populates in-memory stores with two demo accounts, three categories (`CAT-1` Laptops, `CAT-2` Phones, `CAT-3` Accessories), and six sample products (`PRD-1` to `PRD-6`, including an out-of-stock item `PRD-4` for testing stock rules):

| Role | Email Login | Password |
|---|---|---|
| **Admin** | `admin@shop.com` | `admin123` |
| **Customer** | `customer@shop.com` | `pass1234` |

---

## Architecture & UML Documentation

Full architectural documentation is available in [`docs/Phase2-Design-Document.pdf`](docs/Phase2-Design-Document.pdf) (and its editable source [`docs/Phase2-Design-Document-Editable.html`](docs/Phase2-Design-Document-Editable.html)), covering:
- System overview, package layout, and team task distribution
- **Class Diagrams** (`org.example.model` domain model + SOLID service/repository/CLI layers)
- **Object Diagram** (post-payment JVM runtime snapshot)
- **Activity Diagram** (checkout, validation, retryable payment, and fulfillment)
- **Component Diagram** (logical modules and provided/required ports)
- **Deployment Diagram** (local JVM 17 runtime and external gateway abstraction)
- **Sequence Diagram (Bonus)** (`payOrder` end-to-end flow)
- **SOLID Refactoring Summary** and **GitHub Workflow**

---

## Git Branching & Commit Policy

- `main`: Stable final release (`init` + verified releases)
- `develop`: Team integration branch after mutual Code Review
- `member-1` / `member-2`: Personal branches created from `develop`
- `feature/*`: Feature branches merged into `member-*` via Pull Requests (`feature/*` -> `member-*` -> `develop` -> `main`)
- **Commit Convention:** `<type>: <short summary>` in imperative English (<= 72 characters) with an optional body explaining the SOLID issue addressed.
