# Seller Verification and Payout Provider Decision

**Status:** Decision required — no provider selected or approval recorded

**Related issue:** [#3 — Choose seller verification and payout provider](https://github.com/mahendra-shinde/day2/issues/3)

**Source:** `SRS.md`, Version 1.0 (Draft), sections 1.4–1.5, 2, 3.2, 4.1, 4.5, 5, 6.2, 7.2–7.3, 8, and 11

## 1. Purpose and decision boundary

Record the stakeholder decisions and integration requirements for seller identity/business verification and seller payouts. This document is a decision template and requirements baseline, not a provider recommendation or approval. Provider names, launch geography, applicable policies, and approvers remain unconfirmed until entered and approved below.

Verification and payout are separate decisions. Stakeholders may select one provider for both only if they explicitly approve that scope and the provider meets both sets of requirements.

## 2. Decision record

Complete one record for each capability. Do not treat a candidate, evaluation, or populated draft as an approval.

| Decision | Verification provider | Payout provider |
|---|---|---|
| Decision status | **Pending stakeholder decision** | **Pending stakeholder decision** |
| Selected provider and product | Not selected | Not selected |
| Accountable owner (name and role) | TBD | TBD |
| Required approvers (names and roles) | TBD | TBD |
| Approval evidence and date | Not approved / TBD | Not approved / TBD |
| Alternatives evaluated | TBD | TBD |
| Rationale and trade-offs | TBD — record after evaluation | TBD — record after evaluation |
| Applicable countries, currencies, and seller types | TBD; depends on launch-market and legal-entity decisions | TBD; depends on launch-market, currencies, and legal-entity decisions |
| Contract, pricing, and support terms | TBD | TBD |
| Dependencies or conditions | TBD | TBD |

### Evaluation questions

Record evidence and a disposition (meets, does not meet, or unresolved) for each applicable question. Do not infer that a provider supports a capability without validation.

- Can it serve the approved launch countries, legal entity, currencies, and individual and business seller types?
- Which identity, business, tax, payout, and contact data does it require, and what evidence or seller actions are needed?
- What verification decisions, review paths, restriction reasons, and status-change notifications can it return?
- What payout destinations, currencies, settlement statuses, reversals, reconciliation records, and support processes does it support?
- What are its API and webhook authentication, integrity, idempotency, timeout, retry, versioning, sandbox, rate-limit, and availability characteristics?
- What are the fees, contractual obligations, data locations, subprocessors, retention/deletion terms, incident support, and exit/export options?
- What operational fallback is available during provider outage, review delay, or an unresolved result?

## 3. Seller onboarding data requirements

**SRS baseline:** FR-006 requires sellers to provide required identity, business, tax, payout, and contact information before listing or receiving settlement. The SRS does not define exact fields, evidence, seller-type rules, provider collection method, or retention periods. Those details require provider, legal/compliance, privacy, and product decisions; the categories below do not authorize collecting every example.

| Data category | Requirement and examples to validate | Decisions still required |
|---|---|---|
| Identity | Collect only the identity attributes and evidence required for the approved seller type, provider, and jurisdiction. Possible examples for evaluation include a legal name, date of birth, address, or identity document. | Exact fields, acceptable evidence, collection/verification channel, access, and retention. |
| Business | For a business seller, determine whether legal/trading name, registration details, beneficial-owner or representative details, or business evidence are required. | Which seller types are allowed and which fields/evidence apply to each. |
| Tax | Collect the tax information required for the approved launch market and seller type. | Applicable tax identifiers, declarations, validation, access, and retention. |
| Payout | Collect or tokenize the destination and account-holder information required by the approved payout provider. | Supported destination types/currencies, who collects sensitive details, what the marketplace may store, and payout eligibility. |
| Contact | FR-004 and FR-006 require user contact details. | Required contact channels, verification, notification preferences, and any provider-specific contact needs. |
| Consent and notices | Identify notices, acknowledgments, or consent required before transferring seller data to a provider. | Legal basis, notice wording, capture evidence, and withdrawal/retention behavior. |
| Provider references and results | Determine the minimum provider account/reference IDs, status, timestamps, reason codes, and reconciliation data needed to operate the workflow. | Exact fields, source of truth, retention, visibility, and deletion behavior. |

For each approved field, document: purpose and source; whether it is collected by the marketplace or provider; required/conditional status by seller type and jurisdiction; sensitivity and access roles; transport/storage protection; retention/deletion rule; and whether a provider reference can be stored instead of the underlying value. Do not put real personal, tax, identity-document, or payout-account data in this decision record.

## 4. Verification and payout outcomes

The following is a **proposed internal outcome vocabulary for stakeholder review**, not an agreed provider mapping or marketplace policy. Keep identity verification separate from payout-account readiness and from listing/settlement eligibility.

| Candidate outcome | Meaning to represent | Conservative handling pending approved policy |
|---|---|---|
| Not started | No verification attempt is recorded. | Do not treat as complete. |
| In progress | A provider check or review is underway. | Do not treat as complete. |
| Action required | The seller or operator must provide information or resolve an issue. | Keep eligibility blocked until the requirement is resolved. |
| Pending review | Automated checks are inconclusive or a review is outstanding. | Do not treat as complete. |
| Verified | Required checks for the approved scope have passed. | This alone does not establish payout readiness or override other eligibility rules. |
| Rejected | Verification was declined. | Do not enable eligibility; preserve an approved reason/category and appeal or support route if policy provides one. |
| Restricted | The provider or an authorized marketplace decision restricts the seller or a capability. | Block affected capability pending an authorized decision. |
| Provider unavailable / result unknown | A timeout, outage, invalid callback, or unresolved provider result prevents a reliable decision. | Never convert an unknown result into success; retain a recoverable state and alert/monitor it. |
| Expired or re-check required | A previously valid result needs renewal or review, if applicable. | Eligibility effect and re-check cadence require stakeholder approval. |

Define and approve the provider-to-internal status mapping, reason-code handling, manual-review authority, seller communications, appeal path, re-check triggers, and audit requirements before implementation. Define `listing eligibility`, `settlement eligibility`, and `payout execution status` independently; no provider result should silently determine all three.

**SRS constraints:** BR-001 says a seller cannot publish listings until required verification is complete. FR-006 requires the specified information before listing or receiving settlement. BR-003 also requires a seller to be eligible to sell. The exact checks, rules for partial approval, settlement holds, and payout release conditions remain open decisions (SRS section 11); obtain policy approval rather than inventing thresholds.

## 5. Integration requirements and constraints

These are requirements to carry into detailed design and provider evaluation. Any provider-specific capability, service level, or contractual term remains to be verified.

1. **Data protection and least privilege:** Collect only approved, necessary data. Restrict access by role and purpose; protect data in transit and at rest; keep credentials/secrets outside source control; avoid logging sensitive identity, tax, payout, or authentication data. Apply SRS NFR-009, NFR-010, NFR-012, NFR-020 and section 5.3.
2. **No raw buyer card data:** The SRS prohibits storage of raw payment-card numbers and security codes (FR-035). Keep seller payout-account handling distinct; decide explicitly what payout data the marketplace may receive or retain.
3. **Explicit integration contract:** Document provider API versions, authentication and secret rotation, required data, request/response schemas, status and error mapping, timeouts, retry/backoff, idempotency, rate limits, webhook verification/replay protection, and data retention for each integration (SRS section 6.2).
4. **Safe failure and recovery:** Do not report verification or payout success on timeout or ambiguous results. Record a recoverable status, expose actionable next steps to authorized users, and monitor/alert on failures (SRS NFR-006, NFR-008, NFR-017).
5. **Callbacks and duplicate delivery:** Authenticate and validate provider notifications; make processing idempotent; retain provider references and correlation identifiers needed for reconciliation. Define handling for out-of-order, duplicate, delayed, and invalid events.
6. **Audit and reconciliation:** Record actor, action, target, timestamp, result, and relevant request/correlation ID for administrative and financial actions (FR-068–069). Define verification-decision and payout reconciliation records, access, retention, and export behavior.
7. **Environment and operations:** Validate sandbox/test access, production credential separation, deployment/configuration ownership, monitoring, support escalation, provider incident handling, and an approved operational fallback. Do not promise manual approval or alternate-provider processing until authorized.
8. **Eligibility and settlement policy:** Configure approved listing, settlement, hold, refund, dispute, chargeback, and payout rules; provider integration must not invent or bypass those rules (FR-038, BR-005). The exact policy remains undecided in SRS section 11.
9. **Launch scope dependency:** Confirm launch country/countries, legal entity, seller types, currencies, tax model, and applicable privacy/compliance obligations before choosing fields or enabling production processing (SRS sections 1.2, 1.5, and 11).

## 6. Ownership and approval

Names are deliberately unassigned. The accountable product/business owner must identify the people and record their decision evidence before the provider choice is considered approved.

| Responsibility | Proposed accountable role(s) | Name/status |
|---|---|---|
| Business outcome, launch scope, seller experience | Product owner / marketplace business owner | TBD |
| Verification requirements and seller policy | Seller operations / trust and safety owner | TBD |
| Payout flow, fees, reconciliation, and settlement policy | Finance owner | TBD |
| Legal basis, jurisdiction, notices, and provider contract | Legal / compliance / privacy approvers, as applicable | TBD |
| Security, data handling, and integration risk | Security / privacy / architecture approvers, as applicable | TBD |
| Delivery, operations, monitoring, and recovery | Engineering / platform operations owner | TBD |
| Final decision approval | Accountable business owner plus required control-function approvers | TBD — no approval recorded |

## 7. Decision completion checklist

- [ ] Confirm launch geography, legal entity, seller types, currencies, and applicable policies.
- [ ] Select verification and payout providers independently, or document and approve a shared-provider choice.
- [ ] Record alternatives, evidence, trade-offs, rationale, named owner, required approvers, approval date, and any conditions.
- [ ] Approve the field-level onboarding inventory, collection channel, data handling, access, and retention.
- [ ] Approve outcome mapping and listing, settlement, and payout eligibility rules, including failure and review paths.
- [ ] Validate integration, security, privacy, operational, reconciliation, and exit requirements against provider evidence and contracts.
- [ ] Update this record with the approved decision and link its evidence; then update issue #3.

**Current disposition:** The requirements and decision placeholders are recorded. Provider selection and stakeholder approval remain outstanding; this document does not satisfy those decisions by itself.
