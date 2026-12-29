# Task: critical review of the Context Manager. Report only, do not fix

Review the whole service as it is now, not only recent changes. It will hold contract data for financial processes, so silent data loss or corruption is the worst outcome. It has never been deployed, so API and schema changes are still cheap.

Do not change production code, tests, config, migrations or docs. You may run the test suite and write temporary tests to prove a problem. Use a disposable local database, delete those tests afterwards and leave the working tree clean.

## Context

The service keeps large documents in PostgreSQL so that Zeebe variables hold only small references. An entrypoint calls `PUT /contexts:open` when a business event arrives. Workers then read payloads, append contract revisions, write variables and close the context.

It should guarantee that:

1. A known opening payload for the same (tenant, eventKey) never writes again until its context is purged.
2. A stale write never replaces a newer contract revision when `expectedRevision` is given.
3. Contract history has no gaps or duplicate revision numbers, and survives the purge of any single context.
4. A failed operation leaves nothing half-written.
5. One tenant can never read or change another tenant's data.
6. Oversized or excessive requests cannot exhaust the service.

Try to break each one. Do not assume that comments, docs or existing tests are right.

## Deliberate decisions

Do not report these merely for existing. Do report them if the implementation is wrong, or if you find a concrete harmful scenario beyond the one described:

- Variable writes may omit `expectedRevision`, making them last-writer-wins.
- `:open` appends a new payload without `expectedRevision`. A status arriving late for the first time can therefore become the head.
- A conditional retry is recognized only at revision `expectedRevision + 1`.
- Unconditional appends make 5 optimistic attempts, then take an advisory lock.
- The TTL can expire a context whose process is still running. The service does not call Camunda.
- Purged contexts return 404, and purging ends duplicate protection.

## Where to look

- **Concurrency:** `:open`, append, variable write, close, expiry, purge and `deleteUnreferenced` running against each other in every relevant pair. Also several service instances sweeping at once.
- **Transactions:** boundaries, isolation level, work done after a commit or outside a transaction, and responses lost after a successful commit.
- **Hashing:** canonicalization, number precision, null versus missing fields, and what is included in the hash.
- **Data model:** missing constraints, indexes that do not match the queries, and orphaned rows.
- **Load:** large payloads in memory, connection pool exhaustion, long transactions, lock waits, sweep batch size, unbounded queries, and timeouts.
- **API:** wrong or ambiguous status codes, responses a caller could misread, and differences between OpenAPI and the code.
- **Security:** where the tenant comes from and whether callers can forge it, authorization, input validation, and contract data in logs or errors.
- **Operations:** failures that nobody would notice, health checks, shutdown during a write or sweep, and unsafe config defaults.
- **Tests:** guarantees with no test, and tests that would still pass if the behavior broke.
- **Simplicity:** code, config or abstractions that add complexity without a current need.

## Reporting rules

- Every finding needs a concrete scenario: the sequence of steps or input, and the wrong result.
- Before reporting, try to disprove it. Look for the constraint, lock, check or test that already prevents it.
- For Critical and High findings, prove it with a temporary test where practical, and include the essential test code in the report.
- Mark each finding **Proven** (reproduced), **Traced** (followed through the code) or **Suspected** (say what would confirm it).
- Do not report style, naming or formatting, generic best practices, or hypothetical future needs.
- Do not pad the list. If an area is sound, say so.

Severity:
- **Critical:** silent loss or corruption of data, or cross-tenant access.
- **High:** a broken guarantee, or an outage under realistic conditions.
- **Medium:** wrong behavior with limited impact or an easy recovery.
- **Low:** a real but minor problem.

## Output

Reply in chat. Do not create files.

1. **Verdict:** is it ready for a first release? Two or three sentences, naming any blockers.
2. **Findings table,** most severe first: id, severity, confidence, one-line problem, location.
3. **Details for each finding:** scenario, evidence with file and line, impact, and possible fix directions in one or two sentences, with trade-offs. No patches.
4. **Guarantees:** for each of the six, say whether it holds, what enforces it and which test proves it.
5. **Areas with no problems found:** one line each on what you checked.
6. **Not verified:** what you could not check, and why.
7. **Questions for me:** only those whose answer would change a finding or its severity.

Then stop and wait. Do not start fixing anything.
