# Launch market, entity, currencies, and tax model

**Status:** Draft — all decisions and approvals pending  
**Issue:** [#1: Decide launch market, legal entity, currencies, and tax model](https://github.com/mahendra-shinde/day2/issues/1)  
**Source:** [SRS.md](../SRS.md), version 1.0, §11.1

This is an approval-ready decision record, not an approved policy, legal advice,
or an implementation configuration. Named accountable stakeholders must make
and approve the decisions below before detailed design or implementation.
No jurisdiction, entity, currency, rate, provider, or tax treatment is selected.

## Proposed decision package

For stakeholder consideration, start with one explicitly bounded launch market,
one operating entity, and one transaction currency, subject to legal, tax,
commercial, and payment feasibility. This is a scope-minimizing proposal, not
an SRS mandate or an approval. Stakeholders may choose otherwise; document the
choice and impact before proceeding. The SRS excludes international expansion
and multi-region tax/legal configuration beyond the launch market from the
initial release unless separately approved (§1.2, §10).

Complete every row; use “not applicable” only with an explanation and approval.
Owner and approver fields require a named person, not merely a suggested role.
Attach or link to actual approval evidence; do not treat this draft as approval.

| Decision | Value / scope | Rationale and alternatives considered | Decision owner | Approver(s) | Approval date and evidence |
|---|---|---|---|---|---|
| Launch geography | **Unresolved:** countries and applicable subnational regions; buyer, seller, billing, delivery, and fulfillment-origin eligibility; cross-border transactions | **Pending** | **Unassigned** | **Unassigned** | **Pending** |
| Operating legal entity | **Unresolved:** registered legal name, registration jurisdiction and identifier, operating role, and seller-of-record / merchant-of-record responsibilities | **Pending** | **Unassigned** | **Unassigned** | **Pending** |
| Currencies | **Unresolved:** supported listing, display, charge, refund, and seller-settlement currencies; conversion and rounding policy, if any | **Pending** | **Unassigned** | **Unassigned** | **Pending** |
| Tax model | **Unresolved:** applicable tax types and jurisdictions; liable party, registration and collection/remittance responsibilities; tax-inclusive or exclusive prices; treatment of products, shipping, fees, discounts, returns and refunds | **Pending** | **Unassigned** | **Unassigned** | **Pending** |

### Questions for the decision owners

1. What specific territories and domestic or cross-border flows are permitted,
   including where sellers and buyers may be based and where goods may ship?
   Are any subregions excluded?
2. Which entity contracts with buyers and sellers, charges buyers, issues
   documents, and receives or disburses funds? What responsibilities remain
   with each seller? What registrations or agreements are required?
3. Are all prices, charges, refunds, and settlements denominated in the same
   currency? If not, who provides conversion, what exchange rate and timestamp
   apply, who bears conversion costs, and how are partial refunds handled?
4. For each permitted transaction, who determines, collects, reports, and remits
   each applicable tax? Are used or refurbished goods, individual sellers, or
   business sellers treated differently? What exemptions, evidence, and
   effective dates apply?
5. Who owns ongoing rule maintenance and review when territories, laws,
   registrations, rates, or marketplace roles change?

## Implications to resolve before implementation

| Area | Required follow-through after decisions |
|---|---|
| Legal and operations | Legal counsel must assess entity and marketplace roles, registrations, contracting and disclosures, seller verification, consumer protection, privacy, warranty, returns, and electronic-waste obligations for the approved territories. Record required actions and owners; do not infer compliance from this document. |
| Tax and finance | Tax advisers and finance must determine registrations, liable parties, applicable treatment and rates, invoice or receipt requirements, records and retention, reporting and remittance, reconciliation, and adjustments for cancellations, partial refunds, and returns. Determine seller-specific responsibilities for multi-seller orders. |
| Configuration and controls | Define allowed buyer/seller locations and delivery origins/destinations, currencies, effective-dated tax rules and rates, exemptions, and authorized change controls from approved decisions. Specify behavior for unsupported territories/currencies or missing/ambiguous rules; do not silently apply a default tax or enable production checkout until rules are approved and validated. Preserve rule/version and monetary evidence needed to audit orders and adjustments. |
| Checkout and payments | Determine eligibility and tax inputs, display currency and whether prices include tax, and show itemized products, shipping, discounts, fees, tax, and final total before payment. Allocate amounts by seller as applicable; preserve the charged currency and explain conversion if approved. Validate payment and settlement capabilities against the approved geography, entity and currencies without preselecting a provider. Determine invoice/receipt and full or partial refund presentation. |

Relevant SRS requirements include FR-006, FR-028–030, FR-034–040,
FR-051, FR-064, §5.2–5.3, §6.1 and BR-008. In particular, monetary values
must use precise decimals and an explicit currency; the external payment
provider must be approved and raw card data must not be stored.

## Approval and handoff

- **Accountable stakeholder / product decision owner:** **Unassigned**.
- **Legal reviewer and approver:** **Unassigned**.
- **Tax / finance reviewer and approver:** **Unassigned**.
- **Checkout / operations feasibility reviewer:** **Unassigned**.
- **Decision date and approval evidence:** **Pending**.
- **Implementation handoff owner and follow-up references:** **Unassigned / pending**.

Before marking issue #1 complete, record the approved values, rationale, named
decision owners and approvers, dates, and evidence for every decision above;
resolve the applicable implications and record any separately approved scope
exceptions. Until then, the issue remains open and no implementation or policy
is authorized by this record.
