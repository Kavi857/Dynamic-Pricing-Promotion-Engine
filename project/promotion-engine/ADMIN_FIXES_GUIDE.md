# Admin Promotion Management & Coupon Fixes

## Issues Fixed

### 1. Edit, Delete, and Toggle Buttons Not Working
**Root Cause**: These buttons were using the API Gateway (port 8080) which wasn't running or wasn't routing properly.

**Fix**: Updated all admin functions to use the promotion-service directly (port 8085) with proper error handling:
- `editPromo(id)` - Fetches promotion and opens edit modal
- `deletePromo(id)` - Deletes promotion after confirmation
- `togglePromo(id, enable)` - Enable/disable a promotion
- All functions now log errors to browser console for debugging

### 2. Coupon-Based Discounts Not Working
**Root Causes**:
- Case-sensitive coupon code matching (SAVE20 vs save20)
- Inconsistent condition evaluation

**Fixes**:
1. **Case-Insensitive Coupon Matching**: Updated PromotionEngine to match coupon codes case-insensitively
2. **Coupon Code Normalization**: When saving promotions, coupon codes are now automatically stored in UPPERCASE
3. **Improved Condition Evaluator**: Made all list-based condition checks case-insensitive (contains, not_contains, in)
4. **Comprehensive Logging**: Added detailed logs at each evaluation step to help debug issues

---

## How to Create & Test a Working SAVE20 Coupon

### Step 1: Create the Promotion
1. Open **Admin** dashboard
2. Click **"+ New Promotion"** button
3. Fill in the form:

| Field | Value |
|-------|-------|
| Name | SAVE20 |
| Description | $20 off over $100 order |
| Type | **COUPON** |
| Priority | 1 |
| Valid From | (leave empty or set to today) |
| Valid Until | (leave empty or set to future date) |
| Coupon Code | SAVE20 |
| Usage Limit | 0 (unlimited) |
| Enabled | ✓ (checked) |
| Stackable | ☐ (unchecked) |

### Step 2: Add Conditions
Conditions define when the coupon applies. For "$20 off over $100 order":

1. Click **"+ Add Condition"**
2. Set:
   - Field: `cartTotal`
   - Operator: `>=` (greater than or equal)
   - Value: `100`

This means: "Apply when cart total is >= $100"

### Step 3: Add Rewards
Rewards define what discount the coupon gives. For "$20 off":

1. Click **"+ Add Reward"**
2. Set:
   - Type: `FLAT_DISCOUNT`
   - Value: `20`
   - Max: (leave empty)

This means: "Give $20 flat discount"

3. Click **"Create"** button

**Expected Result**: Success toast "Promotion created", modal closes, dashboard refreshes with new promotion listed.

---

## How to Use the SAVE20 Coupon in Checkout

### Test Steps:
1. Go to **Shop** tab
2. Add products to cart (total must be >= $100)
   - For example: 3 items × $40 = $120
3. Click **Cart** tab
4. Enter coupon code: **SAVE20** in "Coupon Codes" field
5. Click **"Proceed to Checkout"** button

### Expected Result:
- **Promotion Evaluation** section shows:
  - SAVE20 promotion as **"SELECTED"**
  - Discount: $20
  - Match reason: "All conditions matched"
- **Pricing Summary** shows:
  - Cart Total: $120
  - Discount: -$20
  - Final Payable: $100 (after delivery charges)

---

## Troubleshooting

### If Coupon is Not Applied:

1. **Check Browser Console** (F12 → Console tab):
   - Look for error messages
   - Check if fetch requests succeeded or failed

2. **Check Promotion-Service Logs**:
   - Look for lines like:
     ```
     Evaluating promotion: SAVE20 (type=COUPON, priority=1)
     Checking COUPON promotion 'SAVE20' - code='SAVE20', provided codes=[SAVE20], match=true
     -> MATCHED! Discount=$20, Cashback=$0
     ```

3. **Common Issues**:

   | Problem | Check | Solution |
   |---------|-------|----------|
   | "Coupon code not provided" | Cart item count in logs | Add more items to reach $100 minimum |
   | "Conditions not met" | Condition value in logs | Increase cart total (add more items) |
   | Button clicks not working | Browser console for errors | Make sure promotion-service is running on port 8085 |
   | Edit modal won't open | Browser console for 404/500 errors | Verify promotion ID is correct and promotion exists |

---

## How to Test Edit & Delete Buttons

### Edit a Promotion:
1. In Admin dashboard, find the SAVE20 promotion
2. Click **"Edit"** button
3. Modal should open with all fields pre-filled
4. Change a value (e.g., description to "Updated description")
5. Click **"Update"** button
6. Dashboard should refresh showing updated promotion

### Delete a Promotion:
1. Find the promotion in Admin dashboard
2. Click **"Delete"** button
3. Confirm in popup dialog
4. Promotion should be removed from list

### Enable/Disable a Promotion:
1. Find promotion in dashboard
2. Click **"Disable"** button (or "Enable" if already disabled)
3. Status should update immediately

---

## File Changes

### Frontend (`frontend/app.js`)
- ✅ `togglePromo()` - Uses direct endpoint + error handling
- ✅ `deletePromo()` - Uses direct endpoint + error handling
- ✅ `editPromo()` - Uses direct endpoint + error handling

### Backend - Promotion Service

#### `PromotionEngine.java`
- ✅ Case-insensitive coupon code matching
- ✅ Detailed logging at each evaluation step
- ✅ Better error messages showing provided vs required codes

#### `ConditionEvaluator.java`
- ✅ Case-insensitive list comparisons (contains, not_contains, in)

#### `PromotionService.java`
- ✅ Automatic UPPERCASE normalization for coupon codes

---

## Test Checklist

- [ ] Start promotion-service on port 8085
- [ ] Create SAVE20 coupon promotion with $100 minimum and $20 flat discount
- [ ] Test Edit button - modify and update a promotion
- [ ] Test Delete button - delete a test promotion
- [ ] Test Toggle button - enable/disable a promotion
- [ ] Add $120+ worth of items to cart
- [ ] Apply "SAVE20" coupon at checkout
- [ ] Verify $20 discount is applied
- [ ] Check promotion-service logs show "MATCHED" for SAVE20
- [ ] Open browser console and verify no errors

---

## Next Steps

If you encounter issues:
1. Check browser console (F12) for frontend errors
2. Check promotion-service logs for backend errors
3. Share the error messages from both locations
4. Share the logs showing the promotion evaluation

The detailed logging will help identify exactly where the issue is (frontend fetch, coupon matching, condition evaluation, etc.)

