
# Manual Test Cases - Expenses (Create Expense, Paid for section)

**Application:** Spliit - https://spliit.app
**Group under test:** https://spliit.app/groups/BAejcFMJgTgp-0jt8owxl/expenses/
**Module:** Expenses > Create expense (focus on the "Paid for" section and how it splits money)
**Test data:** Group participants John, Jane and Jack. Currency Indian Rupee (INR).

| TC ID | Type | Test description | Steps | Expected result | Priority |
|-------|------|------------------|-------|-----------------|----------|
| TC-01 | Positive | Equal split shows the correct share for every participant | 1. Open Create expense in a group configured with INR.<br>2. Enter Title "Team dinner", Amount 900, Paid by John.<br>3. Keep John, Jane and Jack ticked under Paid for. | Each name shows ₹300.00. The three shares add up to exactly ₹900.00. | High |
| TC-02 | Positive | Unticking a participant recalculates the shares | 1. Open Create expense, enter Amount 900.<br>2. Untick Jack under Paid for.<br>3. Note the share beside each name. | John and Jane each show ₹450.00. Jack shows no share. The shares still add up to ₹900.00. | High |
| TC-03 | Positive | Created expense updates Balances correctly (end-to-end) | 1. Create expense "Team dinner", Amount 900, Paid by John, all three ticked.<br>2. Click Create.<br>3. Open the Balances tab. | The expense appears in the list with ₹900.00. John shows a green ₹600.00, Jane and Jack each show a red -₹300.00. Suggested reimbursements lists "Jane owes John ₹300.00" and "Jack owes John ₹300.00". | High |
| TC-04 | Negative | Creating an expense with nobody selected in Paid for is blocked | 1. Open Create expense, enter Title "Team dinner", Amount 900, Paid by John.<br>2. Click "Select none" under Paid for.<br>| The names are highlighted in red, the user stays on the form, and an error message is shown under the list: "The expense must be paid for at least one participant." | High |
| TC-05 | Negative | Custom split that does not add up to the total is rejected | 1. Open Create expense, enter Title "Team dinner", Amount 900, Paid by John.<br>2. Open "Advanced splitting options…" and choose "Unevenly – by amount".<br>3. Enter John 400, Jane 300, Jack 100 (total 800). | The names are highlighted in red, submission is blocked, and an error message is shown under the list: "The amounts add up to ₹800.00, ₹100.00 less than the expense amount (₹900.00)." | High |
| TC-06 | Negative | Non-numeric characters in Amount are not accepted | 1. Open Create expense, enter a title.<br>2. Type "abc" in Amount, then try "12$#" and "10..5". | Alphabets and special characters are blocked and cannot be entered. The decimal point (.) is allowed only once. "abc" is not entered, "12$#" keeps only "12", and "10..5" keeps only "10.5". | Medium |
| TC-07 | Boundary | Rounding when the amount cannot be split evenly | 1. Open Create expense, enter Title "Split rounding", Amount 100, Paid by John, all three ticked.<br>2. Check the share amounts, click Create, and open the Balances tab. | The three shares add up to exactly ₹100.00 (for example ₹33.33, ₹33.33 and ₹33.34). Balances match the shares, with no paisa lost or created. | High |
| TC-08 | Boundary | Zero and the smallest valid amount | 1. Open Create expense, enter Title "Zero check", Paid by John, Amount 0, and click Create.<br>2. Change Amount to 0.01 and check the shares under Paid for. | Amount 0 is rejected with the red highlighted error message "The amount must not be zero."<br>0.01 is accepted, and the shares under Paid for add up to exactly ₹0.01. | High |

## Coverage summary
- Positive: TC-01, TC-02, TC-03
- Negative: TC-04, TC-05, TC-06
- Boundary: TC-07, TC-08

## Why these scenarios
- **Share accuracy (TC-01, TC-02):** the Paid for section decides who owes what, so each person's share must be correct and add up to the total.
- **Balance integrity (TC-03):** end-to-end check that a created expense produces the right balances and suggested reimbursements.
- **Split validation (TC-04, TC-05, TC-06):** an expense with nobody to pay for, a custom split that does not match the total, or invalid amount characters must be blocked before money is miscalculated.
- **Money precision (TC-07, TC-08):** amounts that cannot be divided evenly, zero and the smallest amount are common sources of lost or created paisa.
