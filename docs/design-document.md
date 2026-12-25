# Repair Eligibility Platform – Design Document

**Version:** 1.0  
**Status:** Draft – Pending Mentor Approval  
**Target Approval:** Day 7

## 1. Organisation
- Organisation structure
- Organisation-level data and access
### 1.1 Organisation Structure

- The system will support multiple organisations (companies).
- Each organisation will have its own branches and users.
- Organisation-level data must remain isolated from other organisations.
- Users will be associated with an organisation and assigned a role.

### 1.2 Data Access and Audit

- Users must only access records belonging to their organisation.
- Every claim change must record the user who made the change, the date and time, and the branch from which the change was made.

### 1.3 Open Questions / Assumptions

- The system structure supports multiple organisations as specified in BRD requirement R1.
- The exact organisation onboarding and creation process is not specified in the BRD and requires mentor confirmation.
## 2. Branch
- Branch structure
- Organisation-to-branch relationship
- Branch-level access
### 2.1 Branch Structure

- Each organisation can have multiple branches.
- Every branch must belong to one organisation.
- Branch records must remain associated with their parent organisation.
- The exact branch list and branch creation process require confirmation.

### 2.2 User and Branch Assignment

- Users will be assigned to the branches where they work.
- A user may be associated with the branches assigned to their account.
- Access to claims must follow the user's organisation and branch permissions.

### 2.3 Branch-wise Claim Tracking

- Every claim must be associated with a branch.
- Every claim change must record the branch from which the change was made.
- Claim numbers will be generated separately for each branch and financial year.

### 2.4 Open Questions / Assumptions

- The exact branch hierarchy and branch master data are not specified in the BRD.
- The list of branches and their details must be confirmed before final implementation.
- Delhi NCR and Lucknow are mentioned as regions in the existing plan data; they should not automatically be treated as confirmed branch names.
## 3. User Roles
- Admin
- Organisation Admin
- Branch Manager
- Service Partner
- Technical Officer
### 3.1 Defined User Roles

The system will support the following six roles as specified in the BRD.

**1. Administrator**
- Manages users, rates, limits and the service partner list.
- Assigned to the client administrator and one nominee.

**2. Contact Centre Agent**
- Registers customer claims.
- Updates customer information.
- Approximately 110 agents are expected.

**3. Claims Executive**
- Reviews and approves estimates within the permitted approval limit.
- Approval limit: ₹8,000.

**4. Technical Officer**
- Approves estimates above ₹8,000.
- Handles all replacement decisions.

**5. Service Partner**
- Diagnoses assigned claims.
- Submits estimates and closes assigned claims.
- Can access only claims assigned to that partner.
- Must never see another service partner's claims or rates.

**6. Finance**
- Views approved amounts.
- Supports financial audit activities.

### 3.2 Role-Based Access Control

- Every user must have an assigned role.
- Users must be associated with their organisation and working branches.
- Access must be restricted according to role and branch permissions.
- Service partners must only access their own assigned claims.

### 3.3 Open Questions / Assumptions

- The six roles and their responsibilities are taken from BRD Section 6.
- Exact permissions for each individual screen and action require mentor confirmation.
- The process for creating and managing user accounts requires further design confirmation.
*Note: These roles are proposed and require confirmation.*

## 4. Claim Numbering
- Claim number format
- Unique claim number generation
- Claim number uniqueness rules
### 4.1 Claim Number Format

- Claim numbers will be generated separately for each branch and financial year.
- Proposed format:

  `BRANCH_CODE/FY/SEQUENCE_NUMBER`

- Example: `DEL/2026-27/000001`
- The final format and branch codes require mentor approval.

### 4.2 Number Generation Rules

- Every claim must receive a unique claim number.
- Sequence numbering will start separately for each branch and financial year.
- The backend will generate claim numbers; users cannot manually enter or modify them.
- The system must prevent duplicate numbers.
- Number generation must remain correct when multiple users register claims simultaneously.

### 4.3 Database and Consistency Rules

- Claim number generation must use a transaction-safe mechanism.
- A branch and financial-year-specific counter will be maintained.
- Concurrent claim registrations must be handled safely.
- A claim must be refused if the associated plan's cover was not in force on the date of fault; the date of fault, not the claim registration date, determines cover eligibility.
- If claim creation fails, the number allocation must roll back so that gaps are avoided.
- Issued claim numbers must not be reused.

### 4.4 Open Questions / Assumptions

- Proposed format `BRANCH_CODE/FY/SEQUENCE_NUMBER` requires mentor approval.
- The financial-year start and end dates require confirmation.
- Branch code format and allocation process require confirmation.
- The handling of cancelled or deleted claims must be confirmed.
## 5. Stage Sequence
- Claim registration
- Claim validation
- Technical review
- Repair or replacement decision
- Claim closure
### 5.1 Claim Lifecycle

Every claim must follow the fixed sequence defined in BRD requirement R11.

1. Registered
2. Partner Assigned
3. Diagnosed
4. Estimate Submitted
5. Approved for Repair / Approved for Replacement / Rejected
6. Repaired / Voucher Issued
7. Customer Confirmed
8. Closed

### 5.2 Stage Transition Rules

- A claim must move through the defined stages in the correct order.
- No stage can be skipped.
- The system must reject any invalid stage transition at the backend level.
- Every stage transition must record the person responsible and the date and time.
- Required documents must be present before a claim moves past the approval stage.

### 5.3 Reopening a Closed Claim

- A closed claim may be reopened within 30 days if the same fault returns.
- A reason must be recorded when reopening a claim.
- This is a Should-have requirement under BRD R13.

### 5.4 Open Questions / Assumptions

- The main claim stages are defined by BRD requirement R11.
- Exact transition permissions for each user role require mentor confirmation.
- The detailed reopening workflow requires design confirmation.
- The repair and voucher paths must follow the applicable claim decision.
*Note: The sequence is a proposed draft and requires confirmation.*

## 6. Open Questions and Assumptions
- Record all unanswered client questions affecting design.
- Clearly mark unconfirmed decisions as assumptions.
- Update this section after client or mentor confirmation.
## 6. Open Questions and Assumptions

### 6.1 Confirmed Requirements

- The system will support multiple organisations, each with its own branches and users.
- Users will have assigned roles and working branches.
- Six user roles are defined in BRD Section 6.
- Claim numbers must be unique per branch and financial year, without gaps.
- Claims must follow the fixed stage sequence defined in BRD R11.
- Invalid stage transitions must be rejected by the system.
- Every claim change must record the user, timestamp and branch.

### 6.2 Pending Design Questions

| Question | Current Status |
|---|---|
| What is the final list of branches and their codes? | Pending confirmation |
| What is the exact financial-year definition? | Pending confirmation |
| Is the proposed claim number format approved? | Pending mentor approval |
| What are the exact permissions for each role? | Pending mentor confirmation |
| How should cancelled claims affect claim numbering? | Pending confirmation |
| What are the detailed permissions for reopening a claim? | Pending confirmation |

### 6.3 Assumptions

- The proposed claim number format is BRANCH_CODE/FY/SEQUENCE_NUMBER.
- Branch codes will be unique within an organisation.
- Users will only access data permitted by their organisation, role and branch assignments.
- Detailed role permissions will be finalised during design review.

### 6.4 Approval Tracking

- Design document status: Draft
- Mentor review: Pending
- Mentor approval: Pending
- Target approval deadline: Day 7
## 7. Approval
- Prepared by: Project Team
- Reviewed by: Mentor
- Approval Status: Pending
## 7. Documents and Attachments

### 7.1 Allowed File Types and Size Limit

Based on BRD requirements R15 and R17, the system will support photographs, bills and PDF documents attached to claims.

- Maximum file size: 8 MB per file.
- Allowed photo formats: JPG, JPEG, PNG and WEBP.
- Allowed bill formats: JPG, JPEG, PNG and PDF.
- Allowed supporting document format: PDF.
- The backend must validate the actual file content and file type, not only the file extension or submitted MIME type.
- Files with unsupported formats or files exceeding the size limit must be rejected with a clear error message.
- The allowed file types and size limit must be enforced on the server side.

### 7.2 Required Documents by Claim Type

The BRD requirement R16 states that every claim type must have a required-document list and that claims cannot move past the Approved stage until all required documents are present.

The following document mapping is proposed for implementation and requires mentor confirmation.

| Claim Type | Required Documents |
|---|---|
| EW – Extended Warranty | Invoice/Bill, Serial Number Plate Photo, Fault Photo |
| ADLD – Accidental and Liquid Damage | Invoice/Bill, Serial Number Plate Photo, Damage Photo |
| COMBO – Combined Cover | Invoice/Bill, Serial Number Plate Photo, Fault or Damage Photo according to the claim |

### 7.3 Document Validation and Approval Rules

- Each uploaded document must be linked to its claim and document category.
- The backend must verify file size, actual file type and required document category.
- Invalid files must be rejected with an error response.
- The system must maintain a record of uploaded documents for each claim.
- Before a claim moves to an Approved stage, the backend must verify that every required document for its claim type has been uploaded.
- A claim with missing required documents must be refused from moving to the Approved stage.
- Document validation must be enforced on the backend and cannot be bypassed through frontend requests.

### 7.4 Open Questions and Assumptions

- The 8 MB per-file limit and support for photos, bills and PDFs are confirmed by BRD R15.
- Actual file type validation is required by BRD R17.
- The exact required-document checklist for each claim type is not fully specified in BRD R16. The proposed mapping above requires mentor confirmation.
- The policy for replacing or deleting an uploaded document requires further confirmation.
## 8. Claim Documents and File Upload

### 8.1 Supported File Types and Size Limit

- The system will accept photos, bills/invoices and supporting PDF documents.
- Allowed photo formats: JPG, JPEG, PNG and WEBP.
- Allowed bill formats: JPG, JPEG, PNG and PDF.
- Allowed supporting document format: PDF.
- Maximum file size: 8 MB per file.
- The server must validate file size and actual file content/type.
- File extension and client-provided Content-Type alone must not be trusted.
- Unsupported file types and oversized files must be rejected with a clear error message.

### 8.2 Required Documents by Claim Type

The following document mapping is a proposed implementation assumption pending mentor confirmation.

| Claim Type | Required Documents |
|---|---|
| EW – Extended Warranty | Invoice/Bill, Serial Number Plate Photo, Fault Photo |
| ADLD – Accidental/Liquid Damage | Invoice/Bill, Serial Number Plate Photo, Damage/Fault Photo |
| COMBO – Combined Cover | Invoice/Bill, Serial Number Plate Photo, Fault/Damage Photo |

### 8.3 Document Validation Rules

- Each uploaded document must be associated with a claim.
- The server must enforce the allowed file types and maximum file size.
- The system must check that every required document for the claim type is uploaded.
- A claim must not proceed to the approval stage until all required documents are present.
- Missing documents must result in a validation error identifying the required document.
- Uploaded documents must remain accessible only to authorised users belonging to the claim's organisation and branch.

### 8.4 Open Questions / Assumptions

- The exact required-document checklist for each claim type requires mentor confirmation.
- Allowed file formats and the 8 MB per-file limit are proposed implementation rules.
- Document storage location, retention period and deletion policy require confirmation.
- Access permissions for viewing and downloading claim documents require confirmation.
## 9. Claim Payable Calculation Rules

### 9.1 Estimate Lines

- A repair estimate consists of separate parts and labour lines.
- The system must retain each line's description and amount.
- Labour charges must be checked against the applicable category rate card.
- The total repair estimate is the sum of its parts and labour lines.
- Labour charges exceeding the rate card require Technical Officer approval.

### 9.2 Depreciated Value

The appliance's age is calculated from the invoice date to the date of fault.

The depreciated value is calculated using the following percentages:

| Appliance age | Depreciated percentage |
|---|---:|
| Up to 12 months | 100% |
| Above 12 and up to 24 months | 80% |
| Above 24 and up to 36 months | 65% |
| Above 36 and up to 48 months | 50% |
| Above 48 months | 40% |

Formula:

`Depreciated Value = Invoice Value × Depreciation Percentage`

### 9.3 Repair or Replacement Decision

- Calculate 70% of the depreciated value.
- If the repair estimate is strictly greater than 70% of the depreciated value, the appliance is Beyond Economic Repair (BER).
- A BER claim cannot be approved for repair. A replacement voucher is offered.
- An estimate equal to or below 70% does not meet the BRD's BER condition.

### 9.4 Replacement Voucher

Formula:

`Voucher Amount = Depreciated Value − Total Already Paid on the Plan`

The total paid must include previous payments relevant to the plan.

### 9.5 Maximum Payment Limit

- Total payments on a plan, including repair payments, must never exceed the original invoice value.
- The server must check the remaining payable limit before approving a payment.
- Concurrent approvals must not cause the plan's total payments to exceed the invoice value.
### 9.5.1 Repair Payable Calculation Rules

- A repair estimate consists of individual parts and labour lines.
- Each line must contain a description, estimated amount, and approved amount.
- The approved amount for a line must not exceed its estimated amount.
- The server must calculate and return the payable amount separately for each claim line.
- The total repair payable is the sum of the approved payable amounts of all claim lines.
- The server must validate the total payable against the remaining payment limit of the plan.
- The remaining payment limit is calculated as the original invoice value minus the total amount already paid under the plan.
- The BRD states that if the repair estimate exceeds 70% of the appliance's depreciated value, the claim must be classified as Beyond Economical Repair (BER), and repair approval is not allowed.
- The exact client-approved line-level payable formula and the handling of cases where the remaining payment limit is lower than the approved repair amount require confirmation.

### 9.5.2 Depreciation and Replacement Voucher Rules

- Depreciation is based on the appliance age at the date of fault.
- The applicable depreciation percentages are:
  - Up to 12 months: 100%
  - Above 12 and up to 24 months: 80%
  - Above 24 and up to 36 months: 65%
  - Above 36 and up to 48 months: 50%
  - Above 48 months: 40%
- Depreciated value is calculated by multiplying the original invoice value by the applicable depreciation percentage.
- Replacement voucher value is calculated by subtracting the total amount already paid under the plan from the depreciated value.
- The replacement voucher amount must not be negative.
- Total payments under the plan, including repair payments and replacement voucher payments, must never exceed the original invoice value.
- The applicable depreciation calculation and voucher rounding must follow the documented rounding rule.



### 9.6 Rounding Rule

- All calculations must retain their decimal precision during intermediate steps.
- Amounts must be rounded to whole rupees only at the end of the calculation.
- The same rounding rule must be applied consistently by the backend and its tests.
- The exact tie-breaking rounding mode must be confirmed because the BRD specifies rounding at the end but does not name a rounding mode.

### 9.7 Approval Authority

- Claims Executives can approve amounts up to ₹8,000.
- Amounts above ₹8,000 and all replacement decisions require Technical Officer approval.

### 9.8 Open Questions / Assumptions

- The exact tie-breaking rounding mode requires confirmation.
- The detailed line-level payable formula for individual parts and labour lines requires confirmation.
- The three review cases and their input values must be recorded before implementation testing.
- The applicable labour rate card must be obtained from the client.
- ### 9.9 Hand Calculation Review Cases

These cases are used to verify the server-side payable calculation.

#### Case 1 — Repair Payable (Sample Service Job Sheet)

| Estimate line | Estimated Amount | Approved Amount |
|---|---:|---:|
| Compressor (Part) | ₹6,800 | ₹6,800 |
| Gas charging (Labour) | ₹1,200 | ₹900 |
| Visit charge (Labour) | ₹350 | ₹350 |
| **Total** | **₹8,350** | **₹8,050** |

Hand calculation:

₹6,800 + ₹900 + ₹350 = ₹8,050.

Expected approved repair amount: **₹8,050**.

#### Case 2 — Replacement Voucher (Sample Voucher Advice)

- Invoice value: ₹32,990
- Appliance age: 26 months
- Depreciation percentage: 65%
- Depreciated value: ₹32,990 × 65% = ₹21,443.50
- Amount already paid: ₹2,350
- Voucher before rounding: ₹21,443.50 − ₹2,350 = ₹19,093.50
- Expected voucher after whole-rupee rounding: **₹19,094**.

#### Case 3 — Internal Test Case (Pending Client Review)

- Invoice value: ₹20,000
- Appliance age: 18 months
- Depreciation percentage: 80%
- Depreciated value: ₹20,000 × 80% = ₹16,000
- BER threshold: ₹16,000 × 70% = ₹11,200
- Parts payable: ₹8,000
- Labour payable: ₹2,500
- Total estimate: ₹10,500
- Previous payments: ₹6,000
- Remaining invoice limit: ₹20,000 − ₹6,000 = ₹14,000
- Since ₹10,500 does not exceed ₹11,200, the estimate does not meet the BER condition.
- Expected payable: min(₹10,500, ₹14,000) = **₹10,500**.

This is an internal test case and is not yet confirmed by the client.

**Open clarification:** The client must confirm the exact rounding tie-breaking mode and the line-level payable rules before final acceptance.
## 9.10 Client Data Import Repeatability Verification

**Source File:** SAS_PLANS_19NOV.csv  
**Total Source Rows:** 24,606  
**Database:** PostgreSQL 16.16  
**Import Table:** client_data_import_row

### First Import

The client CSV file was imported successfully into the database.

| Status | Rows |
|---|---:|
| LOADED | 19,569 |
| CORRECTED | 3,303 |
| LEFT_OUT | 1,734 |
| Total | 24,606 |

New rows inserted: 24,606  
Total rows stored: 24,606

### Second Import

The same source file was imported again without clearing the database.

New rows inserted: 0  
Total rows stored: 24,606

The unique constraint on company, source file and source row number prevented duplicate records.

### Verification Results

- Source CSV row count matches the database import row count.
- Database status counts match the generated row report.
- LOADED + CORRECTED + LEFT_OUT = 24,606.
- Re-importing the same file did not create duplicate records.
- Repeat import test passed.

**Status:** Import repeatability verified for the same source file and company.  
**Note:** Import currently uses insert-only duplicate handling; changed source data under the same filename is not automatically updated.
## 9.11 Client Data Report Repeatability Test

**Test Date:** 23 December 2026  
**Source File:** SAS_PLANS_19NOV.csv

### Report Files

- First load report: `backend/target/load1.csv`
- Second load report: `backend/target/load2.csv`

Both reports were generated from the same source CSV file.

### Test Results

| Validation | Result |
|---|---|
| Source rows | 24,606 |
| LOADED | 19,569 |
| CORRECTED | 3,303 |
| LEFT_OUT | 1,734 |
| Loaded + Corrected | 22,872 |
| Source rows − Left Out | 22,872 |
| Report 1 and Report 2 identical | PASS |
| Database duplicate prevention | PASS |
| Maven test build | BUILD SUCCESS |

Both reports were generated successfully and confirmed identical using automated JUnit assertions.

**Final Status: PASS**

The client file loads consistently on repeated runs, database rows remain unchanged on re-import, and report counts match the source file row count minus left-out rows.
## 9.12 Concurrent Claim Number Generation

### Claim Number Format

Claim numbers will follow this format:

`BR001/2026-2027/000001`

- `BR001`: Branch code
- `2026-2027`: Financial year
- `000001`: Sequential claim number, padded to six digits

### Number Generation Strategy

The system will use a database-backed locked counter table instead of a database sequence.

The counter will be maintained separately for each branch and financial year.

During claim registration, the system will lock the relevant counter row,
increment the counter, generate the claim number, and save the claim
within the same database transaction.

This approach is selected to prevent duplicate claim numbers during
concurrent registrations and to avoid gaps caused by rolled-back
counter increments.

### Concurrency Test

An automated test will execute 20 parallel claim registrations
for the same branch and financial year.

Expected results:

- All 20 registrations succeed.
- All 20 claims receive a claim number.
- No duplicate claim numbers are generated.
- The generated sequential numbers are consecutive without gaps.
- The test passes on repeated Maven test runs.

**Status:** Design documented – implementation and testing pending.
## 9.13 Claim Document Upload and Validation

### Allowed Document Formats

The system will accept the following document formats:

- PDF (`.pdf`)
- JPEG images (`.jpg`, `.jpeg`)
- PNG images (`.png`)

### Upload Size Limit

- Maximum file size: 8 MB per document.
- Files exceeding the limit will be rejected with an appropriate error.
- Server-side validation will verify actual file content using Apache Tika instead of trusting the file extension or client-provided MIME type.

### Required Documents by Claim Type

| Claim Type | Required Documents |
|---|---|
| EW | INVOICE, SERIAL_PLATE, FAULT_PHOTO |
| ADLD | INVOICE, SERIAL_PLATE, DAMAGE_PHOTO |
| COMBO | INVOICE, SERIAL_PLATE, FAULT_PHOTO or DAMAGE_PHOTO |

### Claim Stage Validation

- A claim cannot proceed to UNDER_REVIEW until all required documents for its claim type have been uploaded.
- Missing required documents will block the stage transition.
- Invalid file types and oversized files will be rejected by server-side validation.

### Validation Tests

- Allowed file type within size limit: Accepted.
- Incorrect file type: Rejected.
- File exceeding 8 MB: Rejected.
- Missing required documents: Claim stage transition blocked.
- All required documents uploaded: Claim stage transition allowed.

**Status:** Document upload validation and required-document enforcement implemented and tested.

:::
## Claim Number Generation

- Claim numbers are generated separately for each branch and financial year.
- Format: `BRANCH_CODE/FINANCIAL_YEAR/SEQUENCE`
- Example: `BR001/2026-2027/000001`
- A database counter table stores the last sequence number for each company, branch, and financial year.
- Sequence increments are performed atomically inside a database transaction to prevent duplicate claim numbers during concurrent registrations.
- A concurrency test registers 20 claims in parallel and verifies that all 20 claim numbers are unique and consecutive.
