# Badge Approval API Test Demo

Standalone Java 17 Maven project demonstrating tests for an asynchronous badge
approval API. The assessment prompt does not include a live API URL or contract,
so these tests use a local MockWebServer with assumed routes and responses:

- `POST /badges/{badgeId}/approval` starts approval and returns `202 Accepted`.
- `GET /badges/{badgeId}/approval` returns `PENDING` until it returns `APPROVED`.
- A blocked approval request returns `403 Forbidden`.

The asynchronous test uses Awaitility to poll for the terminal state instead of
sleeping for a fixed duration. The blocked-request test verifies the status and
error body. Replace the assumed paths, request, and response details with the
real assessment API contract when it becomes available.

Run the tests from this directory:

```shell
mvn test
```

To run from the repository root:

```shell
mvn -f 06-maven-project\pom.xml test
```
