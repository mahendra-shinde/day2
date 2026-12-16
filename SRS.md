# Software Requirements Specification (SRS)

## Refurbished Electronics E-Commerce Portal

**Version:** 1.0  
**Status:** Draft  
**Date:** 2026-12-16

## 1. Introduction

### 1.1 Purpose

This document specifies the requirements for an e-commerce portal where customers can buy and sellers can list used, tested, and refurbished electronics. The portal will support the complete marketplace lifecycle: product discovery, listing, refurbishment-quality disclosure, checkout, payment, fulfillment, returns, reviews, and administrative oversight.

The SRS is intended for product owners, business stakeholders, designers, developers, testers, operations teams, and third-party integration providers.

### 1.2 Product Scope

The system will provide:

- A searchable marketplace for refurbished electronics.
- Seller onboarding and product listing management.
- Product condition, refurbishment, warranty, and grading transparency.
- Buyer accounts, cart, checkout, payments, shipping, and order tracking.
- Seller order fulfillment and settlement visibility.
- Returns, refunds, disputes, and customer support workflows.
- Reviews and ratings for products and sellers.
- Administrative controls for moderation, users, catalog, orders, payments, and reporting.

The initial release will target web browsers and responsive mobile web. Native mobile applications, international expansion, and peer-to-peer cash transactions are outside the initial release unless separately approved.

### 1.3 Definitions and Acronyms

| Term | Definition |
|---|---|
| Buyer | A registered or guest customer purchasing a product. |
| Seller | An individual or business listing products for sale. |
| Refurbished | A used electronic device that has been inspected, tested, repaired or restored where needed, cleaned, and accurately described. |
| Condition grade | A standardized description of cosmetic and functional condition. |
| IMEI/Serial number | A device identifier used for applicable electronics and warranty or fraud controls. |
| RMA | Return Merchandise Authorization. |
| Marketplace order | A buyer order containing one or more seller fulfillment items. |
| Platform administrator | An authorized user managing portal operations and policy enforcement. |
| Settlement | Funds transferred to a seller after applicable fees, delivery, and return-risk rules. |

### 1.4 Assumptions

- Sellers are legally responsible for ownership, authenticity, accurate listings, and lawful sale of products.
- The portal will use an external payment provider rather than storing raw card data.
- Shipping carriers will expose tracking information through an API or operational upload.
- Product categories, fees, tax rules, supported regions, and return periods will be configurable.
- A seller may be either an individual or a verified business.

### 1.5 Constraints

- The system must protect personal, payment, and device-identification data.
- The system must not claim a product is refurbished unless the seller provides required condition and testing information.
- Platform policies must support applicable consumer-protection, privacy, tax, warranty, and electronic-waste regulations in each operating region.
- The portal should remain usable on current supported desktop and mobile browsers.

## 2. Stakeholders and User Roles

| Role | Responsibilities |
|---|---|
| Guest buyer | Browse and search products; optionally begin checkout; create an account before order completion if required by policy. |
| Registered buyer | Manage profile and addresses; purchase products; track orders; request returns; review purchases. |
| Seller | Complete verification; create and manage listings; process orders; provide shipment information; handle buyer communications. |
| Seller operator | Manage inventory, listings, orders, and reports for an approved business seller. |
| Support agent | Handle buyer and seller inquiries, returns, refunds, and disputes within assigned permissions. |
| Catalog/moderation administrator | Review listings, categories, brands, prohibited items, images, and policy violations. |
| Finance administrator | Review payments, fees, refunds, seller settlements, and reconciliation exceptions. |
| Platform administrator | Manage users, roles, configuration, audit records, integrations, and system health. |

## 3. Overall Product Description

### 3.1 Product Perspective

The portal is a multi-sided marketplace. Buyers interact with the storefront and account services. Sellers interact with seller-management services. Platform administrators use an administrative console. External services may include payment, identity verification, tax calculation, shipping, email/SMS, address validation, image storage, and fraud detection.

### 3.2 High-Level Workflow

1. A seller registers and completes verification.
2. The seller creates a product listing with category, specifications, condition grade, refurbishment details, price, inventory, warranty, and images.
3. The listing is validated and, where required, submitted for moderation.
4. A buyer searches or browses the catalog, compares products, and views full condition and warranty disclosures.
5. The buyer adds an item to the cart, provides delivery details, selects shipping, and pays.
6. The seller receives the fulfillment request, ships the item, and submits tracking.
7. The buyer receives and inspects the item, then may confirm satisfaction, submit a return, or open a dispute.
8. The platform releases settlement according to configured rules and records the complete audit trail.

## 4. Functional Requirements

Priority values: **Must** is required for the initial release; **Should** is desirable; **Could** is optional.

### 4.1 Account and Identity Management

- **FR-001 (Must):** The system shall allow buyers and sellers to register using email and password.
- **FR-002 (Must):** The system shall support email verification and password reset.
- **FR-003 (Should):** The system should support sign-in through approved social or enterprise identity providers.
- **FR-004 (Must):** Users shall be able to manage name, contact details, addresses, notification preferences, and consent settings.
- **FR-005 (Must):** The system shall support role-based access control for buyer, seller, support, finance, moderation, and platform-admin roles.
- **FR-006 (Must):** Sellers shall provide required identity, business, tax, payout, and contact information before listing or receiving settlement.
- **FR-007 (Must):** Administrators shall be able to suspend, reactivate, or permanently restrict accounts with a recorded reason.
- **FR-008 (Must):** Security-sensitive actions shall require re-authentication or multi-factor authentication where configured.

### 4.2 Catalog and Product Discovery

- **FR-009 (Must):** The system shall organize products by configurable categories, brands, models, and specifications.
- **FR-010 (Must):** Buyers shall be able to search by keyword and filter by category, brand, model, price, condition grade, seller, location, warranty, availability, and shipping option.
- **FR-011 (Must):** Buyers shall be able to sort results by relevance, price, rating, newest, and other configured options.
- **FR-012 (Must):** Product pages shall display title, images, specifications, included accessories, condition grade, defects, refurbishment work, test results, warranty, seller, price, stock, delivery estimate, and return policy.
- **FR-013 (Must):** The system shall clearly distinguish refurbished, used/as-is, and other permitted condition states.
- **FR-014 (Should):** Buyers should be able to compare selected products using a category-specific specification table.
- **FR-015 (Must):** The system shall prevent or flag prohibited, counterfeit, stolen, recalled, or otherwise restricted items according to configurable policies.
- **FR-016 (Should):** Buyers should be able to save products to a wishlist and receive availability or price notifications.

### 4.3 Seller Listing and Inventory Management

- **FR-017 (Must):** Sellers shall be able to create, edit, duplicate, publish, unpublish, and archive listings.
- **FR-018 (Must):** A listing shall require category, product identity, condition grade, price, quantity, shipping information, images, and required compliance declarations.
- **FR-019 (Must):** For applicable devices, a listing shall support serial number or IMEI capture, with restricted visibility and uniqueness checks.
- **FR-020 (Must):** Sellers shall describe refurbishment activities, functional tests, battery health where applicable, known defects, replaced components, included accessories, and warranty terms.
- **FR-021 (Must):** The system shall validate required fields, image constraints, price limits, duplicate identifiers, and prohibited claims before publication.
- **FR-022 (Must):** The system shall support listing review statuses: draft, pending review, approved, rejected, suspended, sold out, and archived.
- **FR-023 (Must):** Sellers shall be able to manage stock quantities and receive low-stock notifications.
- **FR-024 (Should):** Sellers should be able to import or export inventory using a supported structured format.
- **FR-025 (Must):** Changes to price, condition, warranty, stock, and device identifiers shall be auditable.

### 4.4 Cart, Checkout, and Orders

- **FR-026 (Must):** Buyers shall be able to add available products to a cart, change quantities, and remove items.
- **FR-027 (Must):** The system shall validate stock and price before order placement and shall reserve stock during the configured checkout window.
- **FR-028 (Must):** Checkout shall collect or select a delivery address, billing details, shipping method, applicable tax, discounts, fees, and final total.
- **FR-029 (Must):** The buyer shall explicitly accept applicable terms, return conditions, and product disclosures before payment.
- **FR-030 (Must):** The system shall support marketplace orders containing items from one or more sellers while maintaining seller-specific fulfillment records.
- **FR-031 (Must):** The system shall generate a unique order number and provide order confirmation through the portal and configured notifications.
- **FR-032 (Must):** Buyers and sellers shall be able to view order status and relevant order history.
- **FR-033 (Must):** The system shall support cancellation according to order status and configured policy, including automatic stock restoration where appropriate.

### 4.5 Payments, Fees, and Settlements

- **FR-034 (Must):** The system shall integrate with an approved payment provider for authorization, capture, refund, and payment-status notifications.
- **FR-035 (Must):** The system shall not store raw payment-card numbers, security codes, or equivalent sensitive payment credentials.
- **FR-036 (Must):** The system shall support configurable platform fees, seller fees, shipping charges, discounts, taxes, and refunds.
- **FR-037 (Must):** The system shall record payment attempts, statuses, provider references, failures, and reconciliation results.
- **FR-038 (Must):** Seller settlement shall be held or released according to configured delivery, return, fraud, and dispute rules.
- **FR-039 (Must):** Finance users shall be able to review settlement statements and export reconciliation data.
- **FR-040 (Should):** The system should support multiple approved payment methods and currencies where enabled by region.

### 4.6 Shipping and Fulfillment

- **FR-041 (Must):** For each seller fulfillment item, the system shall provide the seller with the approved delivery destination, selected shipping service, applicable ship-by deadline, packaging instructions, insurance instructions, and any required label or documentation.
- **FR-042 (Must):** Sellers shall update each fulfillment item through packed and shipped statuses. At shipment, they shall record the carrier and service, shipment date, and tracking identifier when one is issued; when tracking is unavailable, the system shall require a configured exception reason and provide an operational follow-up path.
- **FR-043 (Must):** The system shall show each shipment's current status, carrier, tracking identifier or approved exception, tracking events, and event times to the buyer for that order and to the relevant seller and authorized support users. A carrier tracking link may be shown when available.
- **FR-044 (Must):** The system shall notify buyers about order confirmation, shipment, delivery, delay or delivery exception, cancellation, and return events. Notifications shall relate to the applicable seller shipment in a multi-seller order.
- **FR-045 (Should):** The system should use a carrier-neutral integration boundary for rates, labels, and tracking APIs. It shall also support authorized operational entry or upload of shipment and tracking updates when an API is unavailable or not configured.
- **FR-046 (Must):** The system shall support delivery exceptions and allow authorized agents to record the issue, resolution action, responsible party when determined under policy, timestamps, and audit history.

### 4.7 Returns, Refunds, and Disputes

- **FR-047 (Must):** Buyers shall be able to submit return requests within the applicable policy period.
- **FR-048 (Must):** A return request shall capture order item, reason, description, evidence, and requested resolution.
- **FR-049 (Must):** The system shall issue an RMA or return instructions when a return is approved.
- **FR-050 (Must):** Sellers or authorized support users shall be able to approve, reject, request evidence, and inspect returned items.
- **FR-051 (Must):** The system shall support full and partial refunds, with clear status and reason codes.
- **FR-052 (Must):** The system shall support disputes for materially inaccurate condition, counterfeit items, non-delivery, damage, or other policy-defined issues.
- **FR-053 (Must):** The system shall retain evidence, communication, decisions, timestamps, and audit history for each dispute.
- The proposed policy and implementation requirements are in [the return, warranty, and dispute decision record](decisions/returns-warranty-disputes.md) (§11.6). They are not approved or effective; only approved, jurisdiction-specific rules may be presented as binding or enforced.

### 4.8 Reviews, Ratings, and Communication

- **FR-054 (Must):** Only eligible buyers shall be able to review purchased products and sellers.
- **FR-055 (Must):** Reviews shall support a rating, text, optional images, moderation status, and report action.
- **FR-056 (Must):** Administrators shall be able to moderate reviews that violate policy without silently changing the original content.
- **FR-057 (Should):** Buyers and sellers should be able to communicate through a privacy-preserving order message thread.
- **FR-058 (Must):** The system shall detect or restrict sharing of sensitive payment information in marketplace messages where feasible.

### 4.9 Notifications and Support

- **FR-059 (Must):** The system shall send configurable email notifications for account, order, payment, shipping, return, dispute, and settlement events.
- **FR-060 (Should):** The system should support SMS or push notifications for critical events subject to user consent.
- **FR-061 (Must):** Users shall be able to view notification history and manage non-essential preferences.
- **FR-062 (Must):** Buyers and sellers shall be able to create support requests with category, priority, attachments, and related order or listing.
- **FR-063 (Must):** Support agents shall be able to assign, update, escalate, resolve, and reopen support requests.

### 4.10 Administration, Reporting, and Audit

- **FR-064 (Must):** Administrators shall be able to manage users, roles, categories, brands, condition grades, fees, taxes, policies, and notification templates.
- **FR-065 (Must):** Moderators shall be able to review listings, sellers, images, identifiers, reported content, and policy violations.
- **FR-066 (Must):** The system shall provide dashboards for orders, revenue, fees, refunds, returns, seller performance, inventory, and disputes.
- **FR-067 (Should):** Authorized users should be able to export filtered reports in CSV format.
- **FR-068 (Must):** The system shall record immutable audit events for authentication, authorization changes, listing changes, order changes, payment actions, refunds, disputes, and administrative actions.
- **FR-069 (Must):** Audit records shall include actor, action, target, timestamp, result, and relevant request or correlation identifier.

## 5. Data Requirements

### 5.1 Core Entities

- User
- Role and permission
- Seller profile and verification record
- Buyer address
- Product, brand, category, and specification
- Listing and listing revision
- Device identifier and inspection record
- Inventory record
- Cart and cart item
- Order and order item
- Payment transaction and refund
- Fee and settlement
- Shipment and tracking event
- Return request and RMA
- Dispute and evidence
- Review and moderation decision
- Support ticket and message
- Notification
- Audit event

### 5.2 Data Quality Rules

- Required product disclosures must be present before publication.
- Monetary values must use a precise decimal representation and an explicit currency.
- Timestamps must be stored consistently and displayed in the user’s locale.
- Device identifiers must be protected from unauthorized display and must not be duplicated where uniqueness is required.
- Deleted or restricted records needed for financial, legal, or audit purposes must be retained according to the retention policy.

### 5.3 Privacy and Retention

- The system shall collect only data necessary for marketplace operations, compliance, support, fraud prevention, and accounting.
- Users shall be able to request access, correction, or deletion of eligible personal data.
- Retention periods shall be configurable by data type and jurisdiction.
- Sensitive data shall be encrypted in transit and at rest.

## 6. External Interface Requirements

### 6.1 User Interface

- The storefront shall be responsive and usable on supported desktop, tablet, and mobile browsers.
- Product condition, defects, refurbishment work, warranty, and return terms shall be prominent and understandable.
- Forms shall provide inline validation, accessible labels, error summaries, and recovery guidance.
- Checkout shall display a clear itemized total before payment confirmation.
- Administrative screens shall expose permission-sensitive actions only to authorized roles.

### 6.2 External Services

The system may integrate with:

- Payment gateway and payout provider.
- Identity/KYC and business verification provider.
- Tax calculation service.
- Address validation service.
- Shipping carrier and tracking service.
- Email, SMS, and push notification providers.
- Object storage and image scanning service.
- Fraud, counterfeit, stolen-device, recall, or warranty verification services.

Each integration shall define authentication, timeout, retry, idempotency, error mapping, monitoring, and data-retention behavior.

## 7. Non-Functional Requirements

### 7.1 Performance

- **NFR-001:** 95% of catalog search requests should complete within 2 seconds under normal operating load.
- **NFR-002:** 95% of product-page requests should complete within 2 seconds, excluding third-party assets outside platform control.
- **NFR-003:** Checkout shall prevent duplicate orders when users retry after a timeout.
- **NFR-004:** The platform shall support a capacity target defined before production launch, including concurrent users, listings, orders per minute, and storage volume.

### 7.2 Availability and Resilience

- **NFR-005:** The production platform shall target at least 99.9% monthly availability, excluding approved maintenance.
- **NFR-006:** Critical payment and order operations shall be idempotent and recoverable after transient failures.
- **NFR-007:** Backups shall be encrypted, monitored, tested through restoration exercises, and retained according to policy.
- **NFR-008:** External-service failures shall show an actionable status to users and shall not create a false success state.

### 7.3 Security

- **NFR-009:** Access shall follow least privilege and deny by default.
- **NFR-010:** Passwords shall use a modern adaptive hashing algorithm; secrets shall be stored outside source control.
- **NFR-011:** The system shall protect against common web risks including injection, cross-site scripting, cross-site request forgery, broken access control, and insecure file upload.
- **NFR-012:** Administrative and financial actions shall require stronger authentication and complete audit logging.
- **NFR-013:** Security events and anomalous activity shall be monitored and alertable.

### 7.4 Accessibility and Usability

- **NFR-014:** The storefront and checkout should conform to WCAG 2.2 AA for supported functionality.
- **NFR-015:** Core buyer and seller workflows shall be usable with keyboard navigation and screen readers.

- **NFR-016:** Error messages shall identify the problem and provide a corrective action.

### 7.5 Maintainability and Observability

- **NFR-017:** Services shall expose structured logs, metrics, health checks, and correlation identifiers.
- **NFR-018:** Configuration such as fees, policies, condition grades, and notification templates shall not require code deployment where operationally appropriate.
- **NFR-019:** Changes shall be deployable through repeatable automated build and release processes.
- **NFR-020:** Production diagnostics shall avoid logging passwords, payment credentials, authentication tokens, or unnecessary personal data.

### 7.6 Capacity Targets and SLO Measurement

The launch capacity values below are **unresolved**; no numerical capacity target is approved by this SRS. Stakeholders must complete and approve the target, measurement window, exclusions, and monitoring owner for each row before production launch. Define the load profile (including sustained and peak demand where applicable) as part of the approval. “Monitoring owner” means the accountable operations role/team and its on-call contact; names are also unresolved.

| Metric | Launch target | Measurement definition | Measurement window / load profile | Exclusions | Monitoring owner |
|---|---|---|---|---|---|
| Concurrent users (NFR-004) | **TBD — stakeholder approval required** (users) | Define “concurrent user” and the activity/idle-time rule used to count a user. | **TBD — stakeholder approval required** (duration and sustained/peak profile) | **TBD — stakeholder approval required** | **TBD — assign accountable role/team and on-call contact** |
| Listings (NFR-004) | **TBD — stakeholder approval required** (listings) | Define which listing states count toward the limit (for example, published, draft, or archived). | **TBD — stakeholder approval required** (capacity-test duration and target inventory state) | **TBD — stakeholder approval required** | **TBD — assign accountable role/team and on-call contact** |
| Orders (NFR-004) | **TBD — stakeholder approval required** (orders/minute) | Define the counted order event and whether the target applies to successful orders, attempts, or both. | **TBD — stakeholder approval required** (interval, duration, and sustained/peak profile) | **TBD — stakeholder approval required** | **TBD — assign accountable role/team and on-call contact** |
| Storage (NFR-004) | **TBD — stakeholder approval required** (volume and unit) | Specify included stores and data classes, and whether the limit is used or provisioned capacity (for example, database, listing media, backups, and logs). | **TBD — stakeholder approval required** (measurement cadence and planning horizon) | **TBD — stakeholder approval required** | **TBD — assign accountable role/team and on-call contact** |
| Catalog search latency (NFR-001) | 95% of requests within 2 seconds under normal operating load (existing SRS target) | Request-to-response latency; define the normal-load profile and treatment of failed/time-out requests. | **TBD — define the sample window and normal-load profile** | **TBD — define any exclusions** | **TBD — assign accountable role/team and on-call contact** |
| Product-page latency (NFR-002) | 95% of requests within 2 seconds (existing SRS target) | Request-to-response latency; define request scope and treatment of failed/time-out requests. | **TBD — define the sample window and load profile** | Third-party assets outside platform control (existing SRS exclusion); define any others, if approved. | **TBD — assign accountable role/team and on-call contact** |
| Production availability (NFR-005) | At least 99.9% monthly (existing SRS target) | Define the availability probe, eligible user-facing services, and treatment of partial outages. | Calendar month (existing SRS window) | Approved maintenance (existing SRS exclusion); define its approval and accounting rules. | **TBD — assign accountable role/team and on-call contact** |

Capacity targets and any changes to the existing latency or availability targets require stakeholder approval; values marked **TBD** are not approved requirements. Record the approver and approval date with the completed targets. Configure monitoring and alerting against the approved definitions and thresholds before launch.

## 8. Business Rules

- **BR-001:** A seller cannot publish listings until required verification is complete.
- **BR-002:** A listing must disclose known defects and material refurbishment limitations.
- **BR-003:** A product cannot be sold if stock is zero, the listing is suspended, or the seller is not eligible.
- **BR-004:** A buyer may review only an eligible completed purchase and may not review the same order item more than once unless policy permits an update.
- **BR-005:** Seller settlement is subject to configured fees, refunds, disputes, chargebacks, and hold periods.
- **BR-006:** Return eligibility and shipping responsibility depend on the selected return reason and applicable policy.
- **BR-007:** Platform administrators may suspend a listing or account when required to protect users, comply with law, or enforce marketplace policy.
- **BR-008:** All prices, taxes, fees, and refund amounts shown at checkout must be itemized and traceable to the order record.
- **BR-009:** Applicable mandatory legal rights and remedies take precedence over marketplace policy; the system shall not represent a policy deadline or exclusion as limiting those rights.

## 9. Acceptance Criteria for Initial Release

The initial release will be considered ready when:

1. A verified seller can create, submit, and publish a complete refurbished-electronics listing.
2. A buyer can search, filter, inspect condition details, add an item to a cart, pay successfully, and receive an order confirmation.
3. A seller can view the order, provide shipment tracking, and update fulfillment status.
4. A buyer can view delivery progress and submit a return request within policy.
5. An authorized user can approve a refund and see the resulting payment and order statuses.
6. The platform prevents unauthorized access to buyer, seller, payment, and administrative data.
7. Duplicate payment callbacks or checkout retries do not create duplicate orders or refunds.
8. Listings, orders, payments, refunds, disputes, and administrative actions have traceable audit records.
9. Critical external-service failures produce visible, recoverable error states and operational alerts.
10. Accessibility, security, performance, backup restoration, and end-to-end workflow tests meet agreed release thresholds.

## 10. Out of Scope for Initial Release

- Native iOS and Android applications.
- Live auctions, bidding, or barter.
- International multi-region tax and legal configuration beyond the launch market.
- In-house refurbishment-center workflow and repair inventory management.
- Device trade-in valuation and instant buyback.
- Cryptocurrency or cash-on-delivery payments.
- Automated visual grading without human or seller verification.

## 11. Open Decisions

The following decisions must be finalized before detailed design and implementation:

- Launch country or countries, supported currencies, tax model, and legal entity.
- Exact condition-grade definitions and required testing evidence for each category.
- Seller verification and payout-provider choice.
- Payment methods, settlement hold period, and chargeback policy (see 11.4).
- Return window, restocking rules, warranty responsibility, and dispute-resolution policy (see the proposed decision record in 11.6; approval and launch jurisdiction remain pending).
- Initial capacity targets and service-level objectives (see Section 7.6; targets, definitions, exclusions, and monitoring owners remain unresolved until approved).
- Required integrations for stolen-device, recall, counterfeit, and serial-number checks (see the decision-ready proposal in 11.8; stakeholder approval is still pending).

### 11.4 Payment Methods, Authorization, Capture, Refund, Settlement, and Chargebacks

**Decision status: Unresolved; no stakeholder approval is recorded.** This section records the inputs that stakeholders must decide; it is not an approved policy or an authorization to implement. Do not infer a provider, method, geography, amount, time period, or liability allocation. Launch market/currency/legal-entity decisions, payment and payout provider selection, and return/dispute rules are dependencies.

| Workflow | Inputs requiring an explicit decision | Existing SRS guardrails | Approval required |
|---|---|---|---|
| Payment methods and authorization | Launch countries/currencies; enabled payment methods and provider; authorization timing and amount; authorization validity and reauthorization behavior; decline, retry, and failure handling. | Use an approved external provider; do not store raw card credentials; record attempts, statuses, provider references, failures, and reconciliation results (FR-034–FR-037). Payment operations must be idempotent and recoverable (NFR-006). | Product/business owner, finance, and legal/compliance; named approvers and approval date not recorded. |
| Capture | Capture trigger; full versus partial capture; handling of multi-seller orders, split shipments, cancellations, and expired authorizations; capture failure, retry, and reconciliation behavior. | Authorization, capture, and payment-status notifications must be supported by the approved provider (FR-034); payment actions must be traceable and recoverable (FR-037, FR-068, NFR-006). | Product/business owner and finance, with provider/operations review; named approvers and approval date not recorded. |
| Refund | Eligible triggers and timing; full/partial amount calculation, including taxes, fees, shipping, discounts, and returned items; destination; approval authority; failed-refund and reconciliation handling. | Full and partial refunds and reason codes are required (FR-051); refunds must be approved by an authorized user and reflected in payment/order status (Initial Release Acceptance Criterion 5); amounts must be itemized and traceable (BR-008). | Product/business owner, finance, and legal/compliance; named approvers and approval date not recorded. |
| Seller settlement | Payout provider and currency; release trigger; hold duration and any reserve; payout cadence; allocation of fees, refunds, disputes, and chargebacks; negative balances/recovery; handling of delivery, return, fraud, and dispute holds. | Settlement must be held or released by configured delivery, return, fraud, and dispute rules (FR-038); fees, refunds, disputes, chargebacks, and hold periods affect settlement (BR-005); finance must be able to review/export statements (FR-039). | Product/business owner, finance, and legal/compliance; named approvers and approval date not recorded. |
| Chargebacks and external payment disputes | Covered events/reasons; who gathers and submits evidence and by what provider deadlines; escalation/representment authority; loss, fees, and recovery allocation between platform and seller; whether and when related funds are held or debited; communication and audit requirements. | The system must support defined disputes and retain evidence, communications, decisions, timestamps, and audit history (FR-052–FR-053, FR-068–FR-069); settlements account for disputes and chargebacks (BR-005). Provider deadlines and applicable legal/scheme obligations must be confirmed after provider and market selection. | Product/business owner, finance, legal/compliance, and support/operations; named approvers and approval date not recorded. |

**Approval record required to close this decision:** Record each approved value, its rationale, approving stakeholder(s), and approval date here before detailed design or implementation. No decision, rationale, approval owner, or approval date has been supplied; all inputs above remain **TBD — stakeholder approval required**.

### 11.8 Device, recall, counterfeit, and serial-number checks

**Decision status: Pending stakeholder approval.** The following is a proposed baseline for review, not a record of an approved policy, provider, launch geography, or operational target. The accountable stakeholders must approve the choices below before detailed design or implementation.

#### Proposed baseline for approval

For applicable electronic devices, the platform should perform and record these checks before a listing can be published:

| Check | Proposed required check and data source | Proposed accountable owner |
|---|---|---|
| Stolen device | Check the submitted IMEI or serial number against an authoritative lost/stolen-device register that is approved for the launch market. The selected source must define its coverage and distinguish a clear result from a match, an unsupported identifier, and an indeterminate result. No registry or provider has been selected. | Product/compliance owner approves policy, market coverage, and source; integration/operations owner manages the connection and its health; catalog/moderation owner handles exceptions. |
| Recall | Check the product model, market, and serial range when supported against official regulator or manufacturer recall notices, or an explicitly approved source aggregating those notices. No source, market, or refresh target has been selected. | Product/compliance owner approves source and disposition policy; integration/operations owner manages ingestion and freshness; catalog/moderation owner handles affected listings. |
| Counterfeit | Screen the listing and seller-provided provenance evidence using an approved manufacturer/brand-owner verification source or contracted authentication service where available. Do not assume a universal counterfeit registry exists. Suspected matches require human review rather than an automatic finding of counterfeit. No source or evidence standard has been selected. | Product/compliance owner approves evidence and enforcement policy; catalog/moderation owner decides cases; integration/operations owner manages any external service. |
| Serial number | Validate required identifier format and uniqueness within marketplace records. Where an approved authoritative manufacturer, warranty, or device-verification source exists for the product and market, verify the identifier against it; otherwise record that external verification is unavailable rather than treating it as a pass. No provider or coverage has been selected. | Product/catalog owner defines applicability; integration/operations owner manages external verification; catalog/moderation owner handles duplicates and exceptions. |

The stakeholder decision must identify applicable product categories and launch markets; the selected source/provider and source owner for each external check; source coverage, result meanings, update/freshness expectations, permitted use, and contractual/legal constraints; the accountable product/compliance and operational owners; and the policy for matches, uncertainty, overrides, and appeals. Named people, providers, jurisdictions, retention periods, and numerical service targets remain undecided.

#### Proposed listing and review workflow

1. The seller saves a draft and supplies the required device identifier and, when requested, provenance or authenticity evidence. Identifiers remain access-restricted and are not displayed publicly.
2. Before publication, the platform runs every applicable approved check and records its status, source, check time, and reference/correlation identifier in the listing review record. A source must not return a definitive clear result for the platform to treat the check as passed.
3. A passed check allows the listing to continue through the existing listing validation and moderation policy; it does not by itself guarantee approval. A match, duplicate, unsupported identifier, suspected counterfeit, or other inconclusive result moves the listing to **pending review** and prevents publication.
4. An authorized catalog/moderation reviewer examines the available source result and seller evidence, records a reasoned decision, and may approve, reject, or request more information. A confirmed prohibited item is rejected or suspended under the approved policy. Decisions and overrides are attributable and auditable; sellers receive the action and next step without being shown restricted source details.
5. A change to the device identifier, product identity, or applicable market invalidates affected check results and requires rechecking before the listing can be published again. A new adverse result for a live listing places it on hold from further sale and routes it to review; checkout must not complete for a listing on hold.

#### Proposed failure behavior and operational controls

- Timeout, authentication/authorization failure, rate limiting, malformed response, unavailable source, unsupported coverage, and ambiguous results are recorded as **indeterminate**, not as a clean check. Retries must follow the approved integration policy and must not create duplicate review actions.
- If a required check is indeterminate, new or changed listings remain unpublished in **pending review** until a fresh result is available or an authorized reviewer applies an explicitly approved exception. No implicit override or fail-open publication is allowed.
- For a live listing, an adverse or no-longer-valid result places it on hold until rechecked or resolved by an authorized reviewer. A source outage alone is recorded and alerted; it must not be represented as a successful check. Stakeholders must approve the freshness period and any exception policy before launch.
- The integration contract for each selected source must document authentication, timeout/retry behavior, result mapping, source coverage and freshness, monitoring/alert ownership, recovery, audit evidence, data minimization, access control, and retention. Detailed values that depend on the selected source or policy remain open.

#### Approval record required to close this decision

Record stakeholder approval in this section (or link an approved decision record) with approver role/name, approval date, applicable markets and device categories, chosen source/provider for each check, named accountable operational owners, and approved match/indeterminate/failure/override/appeal and data-retention policies. Until this record is complete, the baseline above is a proposal only and implementation is blocked.

### 11.5 Shipping Regions, Carriers, Packaging, and Insurance

**Decision status:** Proposed for stakeholder approval. No launch regions, carrier contracts, packaging policy, insurance allocation, or commercial terms are approved or specified in this SRS.

| Decision | Proposed direction for approval | Stakeholder decision still required |
|---|---|---|
| Regions | Configure an explicit ship-from/ship-to allowlist, including any required subnational or postal-code boundaries; keep the rules data-driven rather than hard-coded. | Launch countries and permitted origin/destination boundaries, exclusions, currencies, and any region-specific restrictions. No geography is assumed here. |
| Carrier approach | Keep the platform carrier-neutral. Sellers fulfill their own seller-specific shipments using an approved carrier/service matrix; support API integration and authorized manual shipment updates. | Whether labels/rates are platform-contracted, seller-arranged, or hybrid; approved carriers and services; who pays for labels; and whether a non-trackable shipment exception is allowed. No carrier or contract is selected here. |
| Packaging | Require a category-appropriate, approved packaging checklist for each shipment, with seller confirmation at fulfillment. | Minimum materials and protection, category-specific handling (including applicable battery/carrier rules), tamper-evidence expectations, packaging cost, and who supplies packaging. No exact material, test, or dimension is set here. |
| Shipping insurance | Do not imply that a shipment is insured unless coverage is explicitly selected and recorded. Capture the approved coverage/declared value, payer, responsible party, and claim owner for each shipment. | Whether insurance is required, optional, or seller-provided; who purchases and pays; coverage limits/exclusions; when shipment risk transfers; and who files and manages claims. No party is assigned responsibility here. |

**Implementation requirements (independent of the final selections):**

- Represent approved ship-from and ship-to coverage, carrier/service eligibility, packaging instructions, insurance rules, and policy version as configurable data. Do not accept an order for a destination or shipping option outside the approved configuration; show the buyer a clear unavailable-shipping reason before payment.
- Evaluate shipping eligibility for each seller fulfillment item, not just the marketplace order as a whole. Preserve the selected service, quoted shipping and insurance charges (where applicable), destination, and policy version on the order so later policy changes do not rewrite historical orders.
- Keep each seller's fulfillment, shipment, tracking events, packaging confirmation, and insurance/claim records separate within a multi-seller order. Give sellers only the buyer delivery details needed to fulfill their own items.
- Give sellers the approved packing instructions and applicable ship-by deadline with the fulfillment request. Require the shipment fields in FR-042 before marking an item shipped, except through the configured, auditable tracking-unavailable process.
- Normalize carrier and authorized manual updates to a timestamped shipment-event history. Show the buyer the latest status and event time, provide a carrier tracking link when available, and retain prior events for support and audit. Do not represent a label-created event as carrier acceptance or delivery.
- Itemize any approved shipping or insurance charge before buyer payment. Record shipment loss/damage reports, evidence, claim owner, and claim outcome without presuming which party bears the cost.

**Approvals required before detailed design or implementation:** accountable product, fulfillment/operations, legal/compliance, and finance stakeholders must record the decisions in this section, including approver names/roles and approval date. Until then, the proposed direction is a review packet only; values that depend on those decisions remain configuration inputs and must not be presented as approved policy.

### 11.6 Return, Restocking, Warranty, and Dispute Policy

**Decision status:** Proposed for stakeholder approval; no policy, jurisdiction, or stakeholder approval is recorded. The [decision package](decisions/returns-warranty-disputes.md) recommends a 30-calendar-day change-of-mind return window and a no-restocking-fee rule, with seller responsibility for seller-offered commercial warranties and seller-fault return shipping. These are review proposals, not approved customer terms. Launch-market selection and legal review are prerequisites; applicable mandatory rights prevail. Record the approved values, rationale, accountable owner, approvers, date, and effective markets before detailed design, implementation, or presenting terms as binding.

