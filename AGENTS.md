<!-- LOVABLE:BEGIN -->
> [!IMPORTANT]
> This project is connected to [Lovable](https://lovable.dev). Avoid rewriting
> published git history — force pushing, or rebasing/amending/squashing commits
> that are already pushed — as it rewrites history on Lovable's side and the
> user will likely lose their project history.
>
> Commits you push to the connected branch sync back to Lovable and show up in
> the editor, so keep the branch in a working state.

## What Lovable manages

Rules outside this block are the project's own. Change the pieces below in
Lovable, not by hand. With the [Lovable MCP](https://mcp.lovable.dev)
connected, `send_message` asks Lovable to do it; otherwise ask the user to
use the editor.

- **Database.** Do not add or edit `supabase/migrations/` or `drizzle/`.
  Ask Lovable to change the schema.
- **Generated files.** Do not edit a file whose header says it is automatically
  generated.
- **AI gateway.** Keep model calls on Lovable's gateway, and keep
  `LOVABLE_API_KEY` out of browser code.
- **Connectors.** Lovable provides native connectors. `list_connectors` shows
  which are enabled; `add_connector` only returns the dashboard link. When a
  connector is enabled, calls go through the connector gateway and need
  `LOVABLE_API_KEY`. When Lovable does not provide one, users can bring their
  own key and store it in Secrets.
- **Secrets.** Lovable manages them. Do not put secret values in the repo.
<!-- LOVABLE:END -->

## Project rules
- Voting logic lives in OO domain classes under `src/domain/` (UI only calls them) — mirrors the course's POO/Java Swing requirement.
- Persistence goes through the `RepositorioVotos` interface; the local repository is a labeled demo fallback until the cloud database is configured — the spec forbids silently swapping the database.
- Keep `urna-cidada-backend/` as an externally deployed Java 21 Spring Boot application; its domain remains framework-independent for Swing reuse, with persistence injected through `RepositorioVotos`, because the web host cannot serve a JVM.
- The REST finalization service replays submitted choices through the existing Java domain and writes only through transactional Firestore; React's existing state machine is presentation/demo behavior, never the authority for accepted votes.
- Package the existing backend domain as a domain-only Maven classifier consumed by the desktop module, so Swing reuses the exact framework-independent classes without bundling Spring or duplicating business rules.
- Swing loads the catalog and submits ballots over HTTP off the EDT; retain raw null-vote input only for server replay and reuse the same ballot ID on retries, so UI remains responsive and Firestore remains the recording authority.
- Resolve FirebaseApp through ObjectProvider when creating Firestore rather than a lazy class proxy, because Firebase Admin initialization must work in the actual Spring context, not only mocked repository tests.
- Finalization audio is presentation-only, attempted once per successfully recorded completed ballot; Java loads an authorized classpath WAV off the EDT and web handles autoplay rejection without affecting voting.
- Browser keypad sounds use a guarded audio helper; missing APIs and device failures must not interrupt button actions or final vote submission.
- Web educational activities use component-local state and a separate content module; no answers are persisted or linked to ballots, keeping the workshop independent of voting.
