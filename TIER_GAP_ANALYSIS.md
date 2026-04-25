# T3 Tier Gap Analysis — sip_intercom

- **Tier:** T3
- **Declared on:** 2026-04-24 (recommendation)
- **Confirmed by:** alex@macrohat.co.uk on 2026-04-25
- **Standard applied:** `C:\_Dev\_Vault\STANDARDS\PROJECT_TIERS.md`
- **Rationale:** see `STATUS.yaml::tier_rationale` (distilled from the now-superseded `TIER_RECOMMENDATION.md`; full source content has been folded into this document).

This file inventories the T3 control rows from `PROJECT_TIERS.md` against the current state of the `sip_intercom` repository as of 2026-04-25. Each row reports current state, gap, and planned closure (date or "tracked separately"). Status legend:

- **GREEN** — control satisfied for current scope.
- **AMBER** — partially satisfied; concrete closure path identified.
- **RED** — control not satisfied; closure work must be queued.

## Inherited rationale (from TIER_RECOMMENDATION.md)

The decisive T3 trigger is **credentials handled on behalf of the user/customer**: the app holds and forwards SIP account passwords to register against a PBX (`lib/main.dart` and `lib/sip_service.dart` carry the registration call site at the time of classification). Secondary T3 pressure: latent GDPR surface in voice/call-metadata if call logging or recording features are added; the product is to be sold externally; plausible enterprise / SOC-2-style procurement demand. Customer-installed distribution model satisfies the T3 tenant-isolation requirement (each customer runs the app against their own PBX), so T3 obligations focus on credentials handling, SBOM/dependency posture, audit logging, incident runbook, and data-export/deletion contract for any future call-log feature.

The counter-case for T2 would require an explicit Alex assertion that (i) the product will not be sold externally, or (ii) credentials held by the app are out-of-scope for the A-trigger. Neither holds; T3 is the honest call.

## Control-by-control gap table

| # | Control (per PROJECT_TIERS.md) | T3 requirement | Current state | Status | Gap / planned closure |
|---|---|---|---|---|---|
| 1 | PRD required | Full PRD + explicit threat-model section | `internal/PRD.md` is a placeholder stub created in this change. No threat model. | RED | Populate PRD with full T3 content including threat-model section. Tracked separately — next governance task after this commit. |
| 2 | TDD required | Full TDD + trust-boundary diagram + isolation design | `internal/TDD.md` is a placeholder stub. No trust-boundary diagram. No documented isolation design (which for this product = "customer-installed; isolation satisfied by distribution model" — must be written down). | RED | Populate TDD; include trust-boundary diagram (device, PBX, optional Macrohat-hosted future surface); explicitly document customer-installed isolation per `PROJECT_TIERS.md:33`. Tracked separately. |
| 3 | Reviewers for PRD / TDD | 3 automated reviewers @ ≥ 9/10 + 1 named external security reviewer | No reviews yet. `STATUS.yaml::review.prd_tdd_external_reviewers_required` carries the T3 expectation. | RED | Engage automated reviewer convergence + a named external security reviewer once PRD/TDD drafts exist. Tracked separately. |
| 4 | Reviewers for code | 5 automated reviewers @ ≥ 9/10 + external penetration test before GA | No reviews yet. `STATUS.yaml::review.code_external_reviewers_required` carries the pen-test expectation. | RED | Code review convergence + pen-test scheduled before GA. Tracked separately; pen-test is a launch-blocker. |
| 5 | RBAC | Per-customer roles, least-privilege default, documented role-review cadence | No app-level roles model exists yet. The app is a single-user-per-device client; "RBAC" for this product surface is mostly N/A on-device, but device-level access (PIN / biometric to unlock SIP credential cache) is in-scope. | AMBER | TDD §"Authentication and access" must define device-level access controls and any admin/operator separation. Document role-review cadence even if minimal ("per-installation; no remote roles"). Tracked separately. |
| 6 | Audit log | Append-only, stored separately from app DB, retention ≥ 1 year, queryable by time/actor/record, integrity mechanism (hash chain / signed records / WORM) | No audit logging in the codebase. No persistence layer at all currently. | RED | Once any persistence (call logs, registration history, configuration changes) is added, an audit log meeting T3 spec must be designed. For a customer-installed mobile app, "stored separately from app DB" most naturally maps to a tamper-evident log file or signed event stream exported on demand. Tracked separately; design decision required at TDD time. |
| 7 | Tenant isolation | Architecture-level required. For customer-installed products: satisfied by distribution model; document explicitly in TDD. | Customer-installed Flutter app. No Macrohat-side multi-tenant boundary exists or is needed. | AMBER | Documentation gap only — TDD must contain the explicit "isolation by distribution model" paragraph per `PROJECT_TIERS.md:33`. No engineering work required. Closes when TDD lands. |
| 8 | Secrets handling | `.env` + Vaultwarden + documented rotation runbook + per-customer secret scope + rotation cadence ≤ 90 days | App handles SIP credentials. `.env.example` placeholder created in this change. No on-device credential storage strategy documented. No rotation runbook. | RED | TDD must specify: (a) on-device credential storage (platform keystore / encrypted preferences), (b) credential entry UX, (c) rotation cadence guidance for customer admins (≤ 90 days), (d) what happens to cached credentials on uninstall. Tracked separately. |
| 9 | Backups | Tested restore monthly + documented RPO/RTO + customer-data-export contract | N/A for the device-side state of a customer-installed app — customer is responsible for their own device backup. Macrohat-hosted future component would carry this requirement. | GREEN (current scope) | Reopens if a Macrohat-hosted backend is added (see upgrade triggers in STATUS.yaml). Document in TDD that current scope has no Macrohat-operated persistent state. |
| 10 | SOC-2 evidence pipeline | Internal evidence pipeline running continuously: quarterly access reviews, change-management log, incident records, backup-test logs, vuln-scan records, TSC mapping doc | No evidence folder for this project. Vault `CHANGELOG.md` already serves the change-management role for the wider org; project-level `internal/CHANGELOG.md` placeholder created in this change. | RED | Stand up the project-side evidence pipeline once PRD/TDD land. Vuln-scan records (dependency-audit output for `flutter_pjsip`, `flutter_vlc_player`, transitive deps) are the most urgent gap. Tracked separately. |
| 11 | Deployment targets | docker02 dev + isolated staging + prod-equivalent pre-prod | N/A — customer-installed app, no Macrohat-operated runtime. Distribution channel (Play Store / App Store / sideload / MDM) is TBD. | AMBER | Document distribution channel decision in TDD; equivalent to "deployment targets" for this product class. `STATUS.yaml::deployment.distribution_channel_pending: true` flags the open decision. |
| 12 | Decommission plan | Documented + tested + customer data export + retention/deletion SLA | Not documented. | RED | TDD §"Decommission" must cover: app-uninstall behaviour (credential cache wipe), customer-data-export contract once any persistence exists, end-of-life policy for the app version, deprecation cadence. Tracked separately. |
| 13 | Dependency posture | Patching cadence + SBOM + vulnerability response SLA | No SBOM. No dependency-audit cadence. Two notable third-party Flutter packages in scope: `flutter_pjsip` 0.0.2-dev.2 (pre-release; PJSIP wrapper handling credentials and audio) and `flutter_vlc_player` ^7.0.0. | RED | Generate SBOM (Flutter / pub.dev tooling), set patching cadence in TDD, document vulnerability response SLA. **The pre-release pinned dependency on `flutter_pjsip` is a separate risk** that should be tracked in `internal/TASKS.md` once that file is populated. Tracked separately. |
| 14 | Incident runbook | Documented + tested in drill + named on-call | None. | RED | Author `internal/playbooks/INCIDENT_RUNBOOK.md` once PRD/TDD land; conduct one drill; record named on-call (Alex by default until org expands). Tracked separately. |

## Cross-cutting items not in the table

- **Repo layout migration.** The repo is a Flutter project with `lib/`, `android/`, `ios/`, etc. directly at root. `REPO_LAYOUT.md` calls for a single `<shippable_artefact_folder>/` subfolder. The minimum adoption applied in this change (root governance + `internal/` skeleton + `STATUS.yaml`) is the layer compatible with a Flutter project structure. A full layout reorganisation that nests the Flutter project under a subfolder is a separate decision tracked under `OPERATIONS/ADOPT_REPO_LAYOUT.md`.
- **Origin migration GitHub → GitLab.** Vault default is GitLab as the primary platform (`AGENTS.md` "Default Working Assumptions"). Current origin is `https://github.com/alexagha/sip_intercom.git`. Tracked as a separate decision; flagged in this change but not executed.
- **Pre-release dependency pin.** `pubspec.yaml` pins `flutter_pjsip: 0.0.2-dev.2`. The pinned change is currently staged in the working tree; this change does not touch it. The pin is a T3 dependency-posture concern (control #13).
- **License selection.** No canonical Macrohat LICENSE template is present under `_Vault/TEMPLATES/`. The `_templates/project_base/LICENSE` placeholder is a guidance file, not a license. `STATUS.yaml::license_pending: true` flags the open decision (proprietary / commercial-app license expected for a paid product).

## Summary — what's RED

Controls currently RED for T3 obligations and queued for follow-up work:

1. PRD population with threat model.
2. TDD population with trust boundaries, isolation paragraph, credential-handling design, decommission plan.
3. PRD/TDD reviewer convergence + named external security reviewer.
4. Code reviewer convergence + pre-GA penetration test.
5. Audit log design (latent — fires when persistence is added).
6. Secrets handling: on-device credential storage strategy + rotation runbook.
7. SOC-2 evidence pipeline stand-up.
8. Decommission plan.
9. SBOM + dependency-audit cadence + vulnerability response SLA (urgent given pre-release `flutter_pjsip` pin).
10. Incident runbook + drill + named on-call.

GREEN at current scope: tenant isolation (by distribution model — pending TDD documentation only) and backups (no Macrohat-operated persistence).

## Closure tracking

These items will be tracked under `internal/TASKS.md` and `internal/CHANGELOG.md` as they progress. This file is updated whenever a control row's status changes.
