# Task: final Context Manager changes before first release

Nothing has been deployed, so there is no existing data or running version to stay compatible with. Work on a new branch. Do not push. No unrelated refactoring.

## 1. Enforce a minimum retention

A very short retention, such as `PT0S`, lets a context be purged in the same sweep that expires it. Its duplicate protection goes with it, so a redelivered `:open` could roll back the contract.

- Reject a `retentionPeriod` below a configurable minimum, default `P7D`, using the existing validation error.
- Apply the same minimum to the `closedRetention` default at startup.
- Tests that need immediate purging may override the minimum.
- If any non-test caller relies on a shorter period, stop and show me.

## 2. Use one error code for closed contexts

- Replace `CONTEXT_ALREADY_CLOSED` with the existing `CONTEXT_CLOSED` in code, OpenAPI, tests, docs and any callers in this workspace.
- Keep the 409 status, and keep `contextId` and `contextStatus` in the `:open` response.
- If the two codes have a meaningful difference, stop and explain it.

## 3. Make TTL expiry visible

Use the metrics library and naming conventions already in this repo. If equivalent metrics exist, reuse them and tell me.

- Add a counter for contexts expired by TTL, incremented by the number of rows each sweep expires, after the transaction commits.
- Add a counter for `:open` calls rejected with 409 `CONTEXT_CLOSED`, tagged by `contextStatus` (CLOSED or EXPIRED).
- Register both at startup so they report 0 before the first event.
- Log a warning with the ids of the expired contexts. Never use context ids, event keys or contract keys as metric tags: each distinct value creates a new time series.
- Do not call Camunda from the sweeper.
- Alert on any context expired by TTL, and on any `:open` rejected with EXPIRED. Do not alert on CLOSED: those are ordinary duplicates. If alert rules live in this repo, add these; otherwise, list them in the summary.

## 4. Check contract chain deletion

Can `ContractRepository.deleteUnreferenced` delete a chain while a concurrent `:open` is attaching a new context to it? Name the constraint, lock or test that prevents it. If nothing does, show it with a failing test against real PostgreSQL and stop before fixing it.

## 5. Document for callers

Update the service docs, keeping their current style:

- when the TTL starts counting, and whether anything extends it;
- the TTL must exceed the longest process, because expiry does not check whether the process is still running;
- what happens after expiry and after purge, including that a new payload for the same eventKey opens a separate context;
- on a 409 `CONTEXT_CLOSED` from `:open`: CLOSED means already processed, so acknowledge the event. EXPIRED means the context timed out, so raise an alert instead of silently acknowledging it;
- PERMANENT contexts are never purged;
- the minimum retention, and why it exists.

## Tests

- Retention below the minimum is rejected, and exactly the minimum is accepted.
- A `closedRetention` default below the minimum fails startup.
- `:open` with a known payload returns 409 `CONTEXT_CLOSED` with the right `contextStatus` for both CLOSED and EXPIRED contexts, and increments the matching counter.
- Expiring N contexts increases the expiry counter by N. A sweep that expires nothing leaves it unchanged.

## Finish

Run the full test suite. If you stop on one item, complete the others first. Then summarize what changed, the answer to 4 with its evidence, the test results and anything you could not verify.
