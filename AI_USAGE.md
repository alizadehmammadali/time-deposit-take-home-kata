# AI usage

## Agent setup

A single agent: **Claude** (Anthropic), running as an agent with access to a sandboxed Linux
shell, the file system and git. I gave it the brief and worked with it step by step:

1. **Analysis.** The agent read the README and the starter code and listed the gaps in the brief
   (repeated runs, time zone for "today", decimal storage, what the update endpoint returns).
   I decided each one; they are in `ASSUMPTIONS.md`.
2. **Safety net first.** The agent ran the original calculator to capture literal expected
   values, and I reviewed the boundary cases (ages 30/31, 45/46, 365/366, rounding, unknown
   plan). These became the characterization tests, committed before any change.
3. **Refactoring.** The agent extracted the interest plans. To double-check the "results must
   be preserved" rule, it compared the old and new calculators on 2,000,000 random inputs
   (bit-identical).
4. **Implementation.** OpenAPI contract, ports and adapters, Flyway schema, integration tests
   with Testcontainers, documentation, with one atomic commit per step.
5. **Review.** I reviewed every change, ran `mvn verify` locally with Docker, and checked both
   endpoints through Swagger UI.
6. **Hardening.** The agent proposed improvements and I chose which to apply: the upgrade to
   Spring Boot 4.2 (kept on the Java 17 baseline the brief asks for), newer Tomcat and
   PostgreSQL driver versions for CVEs reported by the IDE, RFC 9457 problem details, an
   ArchUnit test for the hexagonal boundaries and a GitHub Actions build on Java 17 and 25.
   I rejected others as overengineering for this scope (for example MapStruct for two flat
   DTOs, or extra Spring profiles).

To avoid the usual AI mistakes, every test asserts literal values (none re-computes the formula),
and the code was checked for unused classes, dead code and leftover generated files.

## Model

- Claude Opus 5.5 (Anthropic)

## Cost

- Covered by a flat monthly Claude subscription; no separate API spend.
- Token usage was not tracked separately.
