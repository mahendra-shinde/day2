# Condition grades and testing evidence

**Status:** Proposed decision package — not approved and not an active marketplace policy
**Decision owner(s):** `[UNRESOLVED — assign accountable product, catalog, and compliance stakeholders]`
**Approval date / record:** `[UNRESOLVED — enter only after explicit stakeholder approval]`
**Launch market and applicable legal rules:** `[UNRESOLVED — see SRS §11]`
**Configuration:** [`../config/condition-grades.yaml`](../config/condition-grades.yaml)

This package is prepared for stakeholder review against SRS 1.0. It does not record or imply stakeholder approval. The proposed categories, grade boundaries, listing gates, and evidence fields below need explicit approval before implementation or use as seller policy. The YAML is a proposal, not runtime configuration.

## Traceability

This proposal addresses the SRS definition of a condition grade (1.3), the prohibition on claiming refurbishment without required condition and testing information (1.5), catalog and product-page disclosures (FR-009–FR-013), listing fields and validation (FR-018–FR-022), data quality (5.2), prominent presentation (6.1), known-defect disclosure (BR-002), and the open decision in §11: “Exact condition-grade definitions and required testing evidence for each category.”

## Proposed grade model

Use one condition grade together with a separately displayed condition state. Grades A–C describe cosmetic condition **and** assert that all approved category-required functional and safety checks passed. They are not substitutes for the test record or defect disclosure.

| Proposed grade | Seller-facing meaning | Minimum functional basis |
|---|---|---|
| **A — Excellent** | No notable damage; only negligible cosmetic signs of use under the inspection conditions ultimately approved. | Every applicable, approved category-required check passes. No known functional limitation. |
| **B — Good** | Visible light-to-moderate cosmetic wear, such as surface marks or scuffs, without damage that affects safe operation or intended use. | Same pass basis as A. No known functional limitation. |
| **C — Fair** | Obvious/heavier cosmetic wear, but no damage that affects safe operation or intended use. Every material defect is itemized and shown. | Same pass basis as A and B. No known functional limitation under this proposed model. |

These are qualitative boundaries only. Inspection lighting, viewing distance, cleaning state, allowable mark size/count, structural-damage examples, and the meaning of “safe operation” require category and compliance approval. Until those boundaries are approved, graders must not infer them from this table.

### Separate condition state and refurbishment claim

The listing must also identify its condition state, independently of A/B/C. Proposed states are **Refurbished**, **Used**, and **As-is**; whether all are allowed, and whether “untested” or “nonfunctional / parts-only” states are supported, is unresolved. A/B/C should not be assigned when any required test is failed, incomplete, or not performed. The disposition and allowed listing state for those items require an approved policy; do not silently map them to C.

“Refurbished” may be selected only when the seller records the inspection/testing required for the approved category, reports all required checks as passed, and describes cleaning and any repair/restoration work (including an explicit “none performed / none needed” response where appropriate). A failure, exception, or untested check must not be hidden by a grade. For Used or As-is, permitted test exceptions and the exact publication gate are **unresolved**; any exception must be disclosed if policy allows the listing.

Missing accessories, replaced components, battery measurements, and other facts are not grade adjustments by themselves: record them in the applicable listing fields and disclose them. Do not imply original parts, a specific battery life, a warranty, or a return entitlement from a grade.

## Proposed category-specific evidence

The following is a proposed initial category set, not a category taxonomy already specified by the SRS. Each row describes evidence areas to collect; “required” means proposed for stakeholder approval, not an already approved test standard. Record each check with outcome **Pass / Fail / Not tested / Not applicable**, an explanation for exceptions, and enough context to identify what was checked. For numeric measurements, include the value and unit; acceptance thresholds and measurement methods remain unresolved.

| Proposed category | Evidence/checks to capture | Defects and additional disclosures |
|---|---|---|
| **Phones and tablets** | Power/boot; display and touch; charging and ports; battery health/measurement where available; cameras; speakers and microphones; physical buttons; wireless and cellular connectivity where equipped; sensors/biometrics where equipped; device reset/account-lock state; identifier check where applicable. | Screen/body damage, battery measurement and method, replaced parts, carrier/network or lock restrictions, included charger/accessories. Keep serial/IMEI restricted as required by FR-019. |
| **Laptops and desktop computers** | Power/boot and startup checks; display where built in; keyboard/pointer; battery and charging where equipped; storage and memory diagnostics; camera, audio, ports, wireless/network; operating-system/firmware reset or account-lock state as applicable. | Screen/case damage, battery measurement and method, replaced components, operating-system/license status where applicable, included power supply and accessories. |
| **Monitors and televisions** | Power; panel/image; controls; every advertised input; audio where equipped; remote where supplied; network/smart functions where advertised. | Visible panel defects, ports or features not working, remote/accessories included, smart/network limitations. Pixel-defect acceptance limits are unresolved. |
| **Cameras and lenses** | Power; image capture and sensor; focus; shutter and controls; display/viewfinder; lens operation where included; flash where equipped; card slot; battery/charging; advertised connectivity. | Sensor/lens marks, focus or shutter limitations, replaced parts, battery measurement where available, included lens/cap/accessories. |
| **Audio equipment and headphones** | Power; each channel/output; speakers and microphones where equipped; pairing/connectivity; controls; advertised wired inputs/outputs; battery/charging where equipped. | Channel imbalance, distortion or other observed defects, battery measurement where available, included cables/adapters. Acoustic thresholds and test signals are unresolved. |
| **Game consoles and controllers** | Console power/boot; video/audio output; controller inputs and wireless pairing; ports/network; optical drive where equipped; thermal/fan observations; controller charging where equipped. | Controller drift or damage, drive/network limitations, replaced parts, included controllers/cables/accessories. Thermal limits and test duration are unresolved. |
| **Wearables** | Power; display/touch and controls; pairing; advertised sensors and notification functions; battery/charging; reset/account-lock state. | Display/body damage, sensor exceptions, battery measurement where available, band/accessories included, account-lock limitations. |
| **Other electronics / category not yet mapped** | No grade or refurbished claim should rely on this proposal alone. Catalog owner must define and approve a category-specific check list before activation. | `[UNRESOLVED — add category, applicable checks, defect prompts, and approval reference]` |

“Where equipped/advertised” and “where applicable” do not authorize a seller to omit a check silently: record **Not applicable** with a reason. The final category taxonomy, check-by-check applicability, test methods, required evidence artifacts (for example, checklist, measurement, image, or diagnostic output), reviewer qualifications, and rules for Used/As-is listings all require approval. No external verification provider, jurisdiction, or numerical threshold is assumed here.

## Listing validation and product-page presentation

| Information | Proposed listing capture / validation | Proposed product-page presentation |
|---|---|---|
| Category and grade | Require an enabled category and one approved grade; block grade selection while a category’s checks or grade rules are unapproved. | Show category and grade with the approved plain-language definition; do not render a grade badge without its condition-state context. |
| Condition state / refurbished claim | Require a state. For Refurbished, block publication unless required checks are complete and pass, cleaning and refurbishment work are recorded, and required disclosures are present. Failed, untested, or incomplete checks block A/B/C. The precise gate for Used/As-is is pending policy approval. | Show the state separately and prominently. Never infer Refurbished from a grade or from seller-supplied repair claims alone. |
| Test results | Require an outcome for each applicable approved check, with an exception reason for Fail, Not tested, or Not applicable. Enforce only category rules approved by stakeholders. | Present readable, category-grouped outcomes and relevant measurements/methods; identify exceptions rather than hiding them. |
| Defects, repairs, replacements, accessories | Require answers to category-specific prompts and an explicit disclosure of known material defects, refurbishment work, replaced components, and included accessories (FR-020, BR-002). Validate required answers before publication. | Display material defects, repair/restoration details, replaced components, and included accessories near the grade and test summary (FR-012, 6.1). |
| Warranty and return terms | Capture the listing’s applicable warranty terms and return-policy disclosures required by approved marketplace and launch-market rules; validate presence and consistency before publication. The terms and permitted “none/not offered” values remain unresolved. Never derive warranty or return rights from a grade. | Display the applicable warranty and return policy prominently alongside condition disclosures (FR-012, 6.1); do not imply that grade A/B/C adds coverage or changes policy. |
| Device identifiers and evidence attachments | Apply restricted visibility to serial/IMEI fields and uniqueness checks where applicable (FR-019). Evidence must not expose restricted identifiers or unrelated personal data. | Do not expose restricted serial/IMEI data. Show only approved, privacy-reviewed evidence and disclosures. |
| Publication and audit | Apply FR-021 field/image/claim checks and the approved evidence gates before publication; keep grade, state, test, disclosure, and approval-rule changes auditable under FR-025. | Show only the current published listing revision and its associated disclosures; update the presentation when audited listing data changes. |

These are proposed requirements for validation and presentation, not implemented behavior. The final blocking rules and which evidence is public versus internal require stakeholder, privacy, and compliance approval.

## Decisions required before approval / implementation

1. **Accountability:** name approving product, catalog/quality, and compliance stakeholders; record decision date and reference.
2. **Grades:** approve grade names, boundaries, inspection conditions, treatment of structural damage, and whether another grade or non-grade disposition is needed.
3. **Condition states:** approve permitted states and their mapping to A/B/C; define policy for failed, untested, partially tested, and nonfunctional products.
4. **Categories and checks:** approve the initial category taxonomy, checks per category, applicability, methods, evidence artifact requirements, tester qualifications, and re-test triggers.
5. **Thresholds:** define measurable acceptance thresholds and units where needed (including batteries, display defects, storage, audio, thermal behavior, and connectivity), or explicitly approve a qualitative check where measurement is not suitable.
6. **Disclosure / enforcement:** determine required defect severity prompts, evidence visibility, moderation sampling, consequences for inaccurate evidence, and Used/As-is publication gates.
7. **Privacy / legal:** confirm identifier handling, image/evidence retention, launch-market requirements, warranty/return disclosures, and any mandatory safety or compliance checks.
8. **Operational configuration:** decide who may revise grade/category rules, how revisions are approved/versioned, and how existing listings are revalidated when rules change.

Until these decisions are recorded, this document and YAML remain proposals. Do not represent these definitions as approved policy, claim that an unapproved test standard is met, or use unapproved thresholds to accept or reject listings.
