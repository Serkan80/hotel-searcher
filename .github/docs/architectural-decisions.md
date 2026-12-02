# Architectural decisions

## ADR-001: Compose the test frontend server-side with Qute

*Context:** partials were fetched client-side by `loader.js` (`data-include`).

**Decision:** use `quarkus-qute-web` with `{#include}` for the partials, and load Alpine with `defer` in the head. Tabs stay client-side in one page to keep shared Alpine state. Separate pages per tab is the migration path when tabs must be protected individually. Frontend tests are Java (RestAssured) on the rendered output.

**Consequences:** UI parts can later be omitted per role on the server, and pages protected with `quarkus.http.auth.permission.*`. Alpine braces need a space (`{ active: x }`) because Qute parses `{` + non-space as an expression.

