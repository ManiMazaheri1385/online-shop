# Online Shop (Phase 1, part 2)

A layered, in-memory online shop with a terminal interface.

* `org.example.model` - entities, value objects, enums and domain exceptions (no dependency on other layers)
* `org.example.service` - use cases (one service per area) and the in-memory storage inside them
* `org.example.cli` - terminal menus and console input/output
* `org.example.Main` - entry point

## Run

    mvn package
    java -jar target/online-shop-1.0-SNAPSHOT.jar

or run `org.example.Main` from IntelliJ IDEA.

## Demo accounts

| Role     | Login             | Password |
|----------|-------------------|----------|
| Admin    | admin@shop.com    | admin123 |
| Customer | customer@shop.com | pass1234 |
