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
