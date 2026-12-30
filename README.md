# Task: create a PowerPoint presentation about the Context Manager

Create `context-manager.pptx`, an editable deck I will present to my engineering team. Do not change code, tests, config or existing docs. Do not push.

## Audience and goal

Engineers of all levels, some new to Camunda or to this service. Assume they are smart and busy. The talk lasts about 30 minutes, plus questions. Afterwards they should be able to:

1. explain why the service exists and picture how it works;
2. explain contexts, contract chains and revisions, and how they relate;
3. call it correctly from an entrypoint or worker, including on retries and conflicts;
4. judge when to use it and when not to.

This is a talk, not the documentation on slides. Build intuition first, then the mechanism.

## Sources

Read the current code, tests, OpenAPI spec and service docs first. The code is the authority: verify every endpoint, field, status code, default and guarantee against it. If the outline below contradicts the code, follow the code and tell me.

Do not invent benchmarks, savings, incidents, adoption or reasons. If a number would help but does not exist, leave it out and list it in your summary.

## Running example

Follow one fictional deal through the whole deck: an insertion, a validation result, then an amendment. Use the same ids, colors and revision numbers throughout, so each slide builds on the last. Use clearly synthetic data, never real contracts, clients, credentials or internal hostnames.

## Main slides

Each line is the message to land. Write the final titles yourself, as short full-sentence claims.

1. **Title.**
2. **The problem:** Zeebe carries full documents that it never inspects, which costs broker time and memory and makes Operate hard to read.
3. **The idea:** store the document once and pass a small reference. Use a coat check as the intuition: you carry the ticket, not the coat. Name the pattern (Claim Check) and show process variables before and after.
4. **Where it sits:** entrypoint, Zeebe, workers, Context Manager and PostgreSQL. Show which paths carry references and which carry documents.
5. **Three concepts:** a context is the working space for a business event, a revision is an immutable version of a contract, and a contract chain is the ordered history of those revisions.
6. **Contract chains:** the most important diagram in the deck. Show the insertion's context and the amendment's context side by side, both adding revisions to the same chain. Make it clear that the chain belongs to the contract, that a context only contributes to it, and what "head" means.
7. **One event, end to end:** open, read, append, close, as a simple sequence.
8. **What callers write:** the smallest realistic worker example, using the real SDK or API.
9. **Duplicates are safe:** what `:open` does for a known or new payload, with the context open or closed. Explain idempotency using the redelivery that would otherwise roll the contract back to an old version.
10. **Two workers, one contract:** a timeline showing `expectedRevision`, the 409 and the correct recovery. Compare it to a rejected `git push`: get the latest version, reconsider, try again. Say that recovery is not blindly resending with a new number.
11. **Revision or variable?** What belongs in each, and why variable writes can be last-writer-wins.
12. **Lifetimes:** a context goes from open to closed or expired, then is purged. Its contract chain can outlive it. Show what a caller sees at each stage.
13. **When to use it, and when not to:** general applications of the pattern, good and bad fits. Separate what the service supports today from what the pattern could support elsewhere.
14. **Know the limits:** the few that can surprise a caller or operator, such as TTL versus long processes, late events, and duplicate protection ending at purge. Include what we monitor.
15. **What to remember:** at most five rules for callers, and where to find the docs.

You may merge or split slides if the story improves, but keep the main deck to 13 to 16.

## Appendix, for questions

- Status codes and what the caller should do for each
- Data model: the main tables and how they relate
- How appends handle contention, including the advisory lock fallback
- Key design decisions: choice, reason, trade-off
- Glossary: one or two plain sentences per term

Use a term from the glossary in the main slides only if the slide or its notes explain it in context.

## Design

- If the repo or workspace has a company template, use it. Otherwise use a clean 16:9 design with one common font, a neutral palette and one accent color.
- One idea per slide. Prefer a diagram to bullets whenever the content is a flow, relationship or timeline.
- Keep text short: about 40 words on a slide, excluding diagram labels, code and tables. Put the explanation in the notes.
- Body text at least 18 pt. Code, tables and diagram labels at least 14 pt.
- Give each concept one color and shape across all diagrams. Never rely on color alone.
- Build diagrams, tables and code as native, editable PowerPoint objects, not images. Connectors must be attached to their shapes.
- Use real slide layouts and title placeholders. Add slide numbers, and alt text for diagrams.
- No clip art, decorative icons, stock photos, marketing words or "Thank you" slide.
- Avoid animation. If a diagram needs to build up, use consecutive slides; these do not count towards the limit.

## Speaker notes

For each main slide, write notes I can speak from naturally, in about 60 to 120 words: the point, the intuition or example, and a transition to the next slide. Add a likely question with a short answer where one is obvious. Put code references (file and class) at the end of the notes, not on the slide.

## Process

1. Write the storyline first: the titles alone, read in order, should tell the whole story. Fix it before building.
2. Build the deck.
3. Render every slide to an image and look at each one. Fix overflow, overlap, tiny text, misaligned shapes, crossing connectors and inconsistent colors. Render again after fixing, and repeat until clean.
4. Check every technical claim against the code once more, including those in diagrams and notes.
5. Read it as a junior engineer: is anything unexplained? Then as a senior engineer: is anything obvious, vague or wrong? Fix both.

Do not stop to ask questions. Make a reasonable choice and mention it.

## Finish

Give me the path to the file, then a short summary: the slide titles in order, any contradictions with the outline, anything you could not verify, and the three questions my team is most likely to ask that the deck does not fully answer.
