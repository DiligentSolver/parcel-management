# Booking Cancellation Feature Guide

## Overview

The Booking Cancellation feature allows both customers and officers to cancel parcel bookings with proper validation and soft delete functionality. The system implements a status-based cancellation approach where bookings are marked as 'CANCELLED' rather than being permanently deleted.

## Feature Requirements

### Customer Cancellation

- **User Story**: As a customer, I want to cancel the booking of a parcel whose delivery status is 'booked' using booking ID
- **Soft Cancel**: Status change to 'cancelled' instead of permanent deletion
- **Refund Process**: Booking amount refunded within 5 working days
- **Validation**: Only own bookings can be cancelled

### Officer Cancellation

- **User Story**: As an officer, I want to cancel the booking of a parcel whose delivery status is 'booked' using Booking ID/User name/Customer ID
- **Enhanced Access**: Officers can cancel any customer's booking
- **Restrictions**: Cannot cancel 'delivered' or 'in transit' bookings
- **Refund Process**: Same refund policy as customer cancellation

## API Endpoints

### 1. Customer Booking Cancellation

**Endpoint**: `POST /api/parcel/cancel`

**Authentication**: Required (JWT Token with CUSTOMER role)

**Description**: Allows customers to cancel their own bookings

**Request**:

```json
POST /api/parcel/cancel
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "bookingId": "BOOK12345"
}
```

**Response**:

```json
{
  "bookingId": "BOOK12345",
  "customerName": "Rahul Pase",
  "message": "Booking cancelled successfully! Booking Amount will be refunded to the customer account within 5 working days",
  "status": "CANCELLED",
  "refundAmount": 125.5,
  "cancellationTime": "2025-08-07T14:30:00",
  "cancellationReason": "Cancelled by Customer"
}
```

### 2. Officer Booking Cancellation

**Endpoint**: `POST /api/parcel/officer/cancel`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Allows officers to cancel any customer's booking

**Request**:

```json
POST /api/parcel/officer/cancel
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "bookingId": "BOOK12345"
}
```

**Response**:

```json
{
  "bookingId": "BOOK12345",
  "customerName": "Rahul Pase",
  "message": "Booking cancelled successfully and Booking Amount will be refunded to the customer account within 5 working days",
  "status": "CANCELLED",
  "refundAmount": 125.5,
  "cancellationTime": "2025-08-07T14:30:00",
  "cancellationReason": "Cancelled by Officer"
}
```

## Cancellation Rules

### Customer Cancellation Rules

| Current Status     | Can Cancel? | Notes                              |
| ------------------ | ----------- | ---------------------------------- |
| `NEW`              | ✅ Yes      | Newly created bookings             |
| `SCHEDULED`        | ✅ Yes      | Scheduled for pickup               |
| `BOOKED`           | ✅ Yes      | Confirmed bookings                 |
| `ASSIGNED`         | ❌ No       | Already assigned to delivery agent |
| `PICKED_UP`        | ❌ No       | Parcel already collected           |
| `IN_TRANSIT`       | ❌ No       | Parcel in transportation           |
| `OUT_FOR_DELIVERY` | ❌ No       | Out for final delivery             |
| `DELIVERED`        | ❌ No       | Already delivered                  |
| `CANCELLED`        | ❌ No       | Already cancelled                  |

### Officer Cancellation Rules

| Current Status     | Can Cancel? | Notes                                 |
| ------------------ | ----------- | ------------------------------------- |
| `NEW`              | ✅ Yes      | Newly created bookings                |
| `SCHEDULED`        | ✅ Yes      | Scheduled for pickup                  |
| `BOOKED`           | ✅ Yes      | Confirmed bookings                    |
| `ASSIGNED`         | ✅ Yes      | Officers can cancel assigned bookings |
| `PICKED_UP`        | ✅ Yes      | Officers can cancel picked up parcels |
| `IN_TRANSIT`       | ❌ No       | Cannot cancel parcels in transit      |
| `OUT_FOR_DELIVERY` | ✅ Yes      | Officers can cancel if needed         |
| `DELIVERED`        | ❌ No       | Cannot cancel delivered parcels       |
| `CANCELLED`        | ❌ No       | Already cancelled                     |

## Data Fields

### Request Fields

| Field       | Description               | Required | Example     |
| ----------- | ------------------------- | -------- | ----------- |
| `bookingId` | Unique booking identifier | Yes      | "BOOK12345" |

### Response Fields

| Field                | Description                       | Example                           |
| -------------------- | --------------------------------- | --------------------------------- |
| `bookingId`          | Cancelled booking ID              | "BOOK12345"                       |
| `customerName`       | Name of the customer              | "Rahul Pase"                      |
| `message`            | Cancellation confirmation message | "Booking cancelled successfully!" |
| `status`             | New booking status                | "CANCELLED"                       |
| `refundAmount`       | Amount to be refunded             | 125.50                            |
| `cancellationTime`   | When cancellation occurred        | "2025-08-07T14:30:00"             |
| `cancellationReason` | Who cancelled the booking         | "Cancelled by Customer"           |

## Error Responses

### Booking Not Found (Customer)

```json
{
  "error": "Booking cancel failed, incorrect Booking ID"
}
```

### Booking Not Found (Officer)

```json
{
  "error": "Booking cancel failed"
}
```

### Unauthorized Access (Customer)

```json
{
  "error": "You can only cancel your own bookings"
}
```

### Invalid Status for Customer

```json
{
  "error": "Booking cannot be cancelled. Only bookings with status 'BOOKED', 'NEW', or 'SCHEDULED' can be cancelled"
}
```

### Invalid Status for Officer

```json
{
  "error": "Admin won't be able to cancel the bookings of the parcels, whose booking status is either 'delivered' or 'in transit'"
}
```

### Role Validation

```json
{
  "error": "Only customers can cancel their bookings"
}
```

```json
{
  "error": "Only officers can cancel bookings"
}
```

## Implementation Details

### Soft Delete Approach

- **No Permanent Deletion**: Bookings are never permanently deleted from the database
- **Status Change**: Booking status is changed to `CANCELLED`
- **Data Retention**: All booking information is retained for audit purposes
- **Future Restoration**: Officers can potentially restore bookings by changing status back

### Refund Process

- **Automatic Calculation**: Refund amount equals the original parcel service cost
- **Processing Time**: 5 working days for refund processing
- **Confirmation Message**: Clear communication about refund timeline

### Validation Process

1. **Authentication**: Verify user is logged in with valid JWT token
2. **Authorization**: Check user role (CUSTOMER or OFFICER)
3. **Booking Existence**: Verify booking exists with provided ID
4. **Ownership Check**: Ensure customers can only cancel own bookings
5. **Status Validation**: Check if current status allows cancellation
6. **Update Status**: Change status to CANCELLED
7. **Generate Response**: Create confirmation response with refund details

## Usage Examples

### Web Application Integration

```javascript
// Customer cancellation
async function cancelBookingAsCustomer(bookingId) {
  try {
    const response = await fetch("/api/parcel/cancel", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${getCustomerJWTToken()}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        bookingId: bookingId,
      }),
    });
    const data = await response.json();
    displayCancellationSuccess(data);
  } catch (error) {
    console.error("Cancellation failed:", error);
  }
}

// Officer cancellation
async function cancelBookingAsOfficer(bookingId) {
  try {
    const response = await fetch("/api/parcel/officer/cancel", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${getOfficerJWTToken()}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        bookingId: bookingId,
      }),
    });
    const data = await response.json();
    displayCancellationSuccess(data);
  } catch (error) {
    console.error("Officer cancellation failed:", error);
  }
}

// Display success message
function displayCancellationSuccess(data) {
  const message = `
        <div style="color: green;">
            <h3>Booking Cancelled Successfully!</h3>
            <p><strong>Booking ID:</strong> ${data.bookingId}</p>
            <p><strong>Customer:</strong> ${data.customerName}</p>
            <p><strong>Refund Amount:</strong> ₹${data.refundAmount}</p>
            <p><strong>Message:</strong> ${data.message}</p>
        </div>
    `;
  document.getElementById("cancellation-result").innerHTML = message;
}
```

### Complete Workflow Example

```javascript
// Complete cancellation workflow with confirmation
async function handleBookingCancellation(bookingId, userRole) {
  // Step 1: Confirm cancellation
  const confirmCancel = confirm(
    "Are you sure you want to cancel this booking?"
  );
  if (!confirmCancel) return;

  // Step 2: Perform cancellation based on user role
  try {
    let response;
    if (userRole === "CUSTOMER") {
      response = await cancelBookingAsCustomer(bookingId);
    } else if (userRole === "OFFICER") {
      response = await cancelBookingAsOfficer(bookingId);
    }

    // Step 3: Show success message
    alert(
      `Booking ${bookingId} cancelled successfully! Refund of ₹${response.refundAmount} will be processed within 5 working days.`
    );

    // Step 4: Refresh booking list
    refreshBookingList();
  } catch (error) {
    alert("Cancellation failed: " + error.message);
  }
}
```

## Security Features

### 1. Role-Based Access Control

- **Customer Access**: Can only cancel own bookings
- **Officer Access**: Can cancel any customer's booking
- **JWT Validation**: All requests require valid authentication tokens

### 2. Ownership Validation

- **Customer Bookings**: System verifies booking belongs to authenticated customer
- **Officer Override**: Officers can cancel any booking (with restrictions)

### 3. Status-Based Restrictions

- **Customer Limits**: Limited to early-stage cancellations
- **Officer Limits**: Cannot cancel delivered or in-transit parcels
- **Business Logic**: Prevents cancellation of parcels that cannot be recovered

## Best Practices

1. **Confirmation Dialog**: Always ask for user confirmation before cancellation
2. **Clear Messaging**: Provide clear success and error messages
3. **Status Display**: Show current booking status before allowing cancellation
4. **Refund Communication**: Clearly communicate refund timeline and process
5. **Audit Trail**: Log all cancellation activities for audit purposes

## Future Enhancements

1. **Cancellation Reasons**: Allow users to specify cancellation reasons
2. **Partial Refunds**: Implement partial refund logic based on cancellation timing
3. **Email Notifications**: Send cancellation confirmation emails
4. **Batch Cancellation**: Allow officers to cancel multiple bookings at once
5. **Cancellation History**: Track cancellation history and patterns
6. **Restoration Feature**: Allow officers to restore cancelled bookings
7. **Advanced Refund Logic**: Different refund percentages based on cancellation stage
