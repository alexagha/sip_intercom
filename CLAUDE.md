# sip_intercom — Claude Code Project Brief

> **Vault is canonical.** Read `C:\_Dev\_Vault\AGENTS.md` first for infrastructure,
> standards, and workflows. If this brief conflicts with Vault, Vault wins and
> this brief must be updated.
>
> **Secrets:** `C:\_Dev\_Vault\.env` — never print, log, or commit.

## Tier

**T3 — High assurance.** Confirmed by alex@macrohat.co.uk on 2026-04-25.
See `STATUS.yaml::tier_rationale` and `TIER_GAP_ANALYSIS.md` for the full
rationale and the control-row gap inventory.

T3 obligations most likely to bite first for this product: secrets handling
(SIP-credential UX + on-device storage), SBOM + dependency patching for
`flutter_pjsip` and `flutter_vlc_player`, incident runbook, and the
customer data-export/deletion contract once call-log features land.

## Repo layout (follows Vault `STANDARDS/REPO_LAYOUT.md`)

| Path | Purpose |
|---|---|
| `lib/`, `android/`, `ios/`, `linux/`, `macos/`, `web/`, `windows/`, `test/`, `pubspec.yaml` | Flutter project — the source of the shippable app. Full REPO_LAYOUT migration (nesting under a single `<shippable_artefact_folder>/`) is tracked separately. |
| `internal/PRD.md` | Product requirements (authoritative). **Currently a placeholder stub — populate at PRD gate.** |
| `internal/TDD.md` | Technical design (authoritative). **Currently a placeholder stub — populate at TDD gate.** |
| `internal/CHANGELOG.md` | Internal dev log — every material change. **Placeholder stub.** |
| `internal/reviews/` | Reviewer markdown files, one per round. **Check these when asked to review prior feedback.** |
| `STATUS.yaml` | Machine-readable execution contract (repo root). |
| `TIER_GAP_ANALYSIS.md` | T3 control-by-control gap inventory. |
| `LICENSE` | Repo license. **Currently placeholder; license decision pending — see `STATUS.yaml::license_pending`.** |
| `.env.example` | Local dev env keys. Currently empty placeholder. |

The shipping boundary (single `<shippable_artefact_folder>/` per
`REPO_LAYOUT.md`) is **not yet adopted** for this Flutter project; the
repo currently has the standard Flutter layout at root. This is a known
gap, tracked under `OPERATIONS/ADOPT_REPO_LAYOUT.md` follow-up work.
Nothing under `internal/` ships regardless.

## What this project is

`sip_intercom` is a customer-installed Flutter mobile app that registers
as a SIP endpoint against a customer-operated PBX (e.g., FreePBX) to act
as a building intercom client paired with a 2N Verso (or compatible) door
station. It is intended to be sold as a paid product to external buyers
(commercial real estate / facilities / property management). Phase: early
prototype; pre-PRD; T3 governance scaffolding being put in place ahead of
the full PRD/TDD pass.

## Current state — canonical sources

Do not duplicate current-state facts in this file. They live in exactly
one canonical source each:

| Fact | Canonical source |
|---|---|
| Tier and tier rationale | `STATUS.yaml::tier*` + `TIER_GAP_ANALYSIS.md` |
| T3 control gaps and closure plan | `TIER_GAP_ANALYSIS.md` |
| Machine-readable project status | `STATUS.yaml` |
| Current version, deployed state, release-gate status | `internal/HANDOVER.md` (not yet populated) |
| Release history | `internal/CHANGELOG.md` |
| Open work / deferred items | `internal/TASKS.md` (not yet populated) |
| Business spec | `internal/PRD.md` |
| Code-level spec | `internal/TDD.md` |
| External reviews | `internal/reviews/` |

## Required reading order (first session on this repo)

1. This file.
2. `STATUS.yaml` and `TIER_GAP_ANALYSIS.md` — tier and what's open.
3. `internal/PRD.md` and `internal/TDD.md` — once populated.
4. `internal/reviews/` if present — prior reviewer feedback.

## Before writing code or releasing

1. PRD/TDD must be approved per the T3 reviewer regime (3 automated +
   1 named external security reviewer for PRD/TDD; 5 automated + external
   pen-test before GA for code) — see `STATUS.yaml::review`.
2. Follow the Vault gates: `C:\_Dev\_Vault\AGENTS.md`,
   `STANDARDS/NON_NEGOTIABLES.md`, `STANDARDS/PROJECT_TIERS.md`,
   `STANDARDS/REPO_LAYOUT.md`, `MACHINE_INDEX.yaml`, and the git
   reconciliation gate in the global `CLAUDE.md`.

## Distribution / "deployment" target

Customer-installed Flutter mobile app. No Macrohat-operated runtime in
scope today. Distribution channel (Play Store / App Store / customer
sideload / enterprise MDM) is **TBD** — `STATUS.yaml::deployment.distribution_channel_pending: true`.

## Design principles (non-negotiable invariants)

These are the project-specific invariants. Changing any of them requires
a TDD update + reviewer convergence, not a drive-by edit.

1. **Customer-installed isolation.** The app is shipped, not hosted.
   T3 tenant-isolation is satisfied by the distribution model: each
   customer runs the app on their own devices against their own PBX.
   Adding any Macrohat-operated backend (relay, provisioning portal,
   push bridge) reopens `STRATEGIC_DECISIONS_WATCHLIST.md` "Macrohat
   hosts a multi-tenant product" entry and brings full Macrohat-side
   isolation obligations.
2. **Credentials are first-class.** SIP credentials handed to this app
   must be treated as the customer's secrets: stored in the platform
   keystore (or equivalent encrypted storage), never logged, never sent
   to any non-PBX endpoint, wiped on uninstall. This is the decisive
   T3 trigger; do not regress.
3. **No call recording without explicit PRD scope.** Adding call
   recording or persistent call-log storage flips the GDPR-C trigger
   from latent to definite and imposes retention/deletion contract as
   a launch-blocker. Do not add either capability without a TDD update
   that addresses retention, encryption, and customer-export contract.
4. **Pre-release dependency caution.** `flutter_pjsip` is currently
   pinned at `0.0.2-dev.2` (pre-release). Any version change must be
   reviewed for security and stability before landing.

## Out of scope

- Macrohat-hosted backend services (relay, provisioning, push bridge).
  Adding any of these requires a strategic-decision reopening.
- Multi-tenant infrastructure on Macrohat's side (already satisfied by
  customer-installed model).
- Door-unlock / physical-access-control integration (would move the
  product into a higher-stakes safety-adjacent category).
- Call recording / persistent call logs (until explicitly scoped in
  PRD with a retention/deletion contract).

## External systems / MCP connectors in use

None at present. Future PBX-side integrations and any push-notification
service used must be enumerated in the TDD when added.
