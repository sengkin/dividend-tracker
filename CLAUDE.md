# Rules for AI agents

## Project
Spring Boot API that tracks dividends. Java 17, Maven, H2, Flyway.

## Commands
- Run all tests: `mvn -B verify`

## Code rules
- Controller: HTTP only. No business logic.
- Service: all business logic goes here. Methods that write to the database need `@Transactional`.
- Money: use `BigDecimal`. Never use `double` or `float`.
- Database changes: add a new Flyway file with the next version number. Never edit an old one.

## Before you say "done"
- Run all tests. If one fails, fix the code or report it. Do not change a test just to make it pass.

## Do not
- Do not overwrite uncommitted work that is not yours.
- Do not commit to `main`. Work on your own branch.
- Do not push or merge. A person does that after review.