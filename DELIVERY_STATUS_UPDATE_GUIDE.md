# Delivery Status Update Feature Guide

## Overview

The Delivery Status Update feature allows officers to view and update the delivery status of parcels based on booking ID. This feature provides comprehensive booking details and enables officers to manage the parcel lifecycle effectively.

## Feature Requirements

- **User Story**: As an officer, I should be able to update the Delivery Status of the Parcel based on booking ID
- **Data Display**: System should capture Booking ID and display corresponding data
- **Data Fields**: Booking ID, FullName, Address, Rec_Name, Rec_Address, Date of Booking, Par_Status
- **Update Functionality**: Officer should be able to update parcel status to predefined values
- **Default Status**: All new bookings default to "NEW" status

## API Endpoints

### 1. Get Delivery Status Information

**Endpoint**: `GET /api/parcel/officer/delivery-status/{bookingId}`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Retrieves booking details for delivery status update

**Request**:

```
GET /api/parcel/officer/delivery-status/BOOK12345
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
{
  "bookingId": "BOOK12345",
  "fullName": "Rahul Pase",
  "address": "TCS Indore",
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "dateOfBooking": "2025-08-06T15:00:00",
  "currentParcelStatus": "NEW"
}
```

### 2. Update Delivery Status

**Endpoint**: `PUT /api/parcel/officer/delivery-status/{bookingId}`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Updates delivery status for a booking

**Request**:

```json
PUT /api/parcel/officer/delivery-status/BOOK12345
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "newParcelStatus": "PICKED_UP"
}
```

**Response**:

```json
{
  "bookingId": "BOOK12345",
  "fullName": "Rahul Pase",
  "address": "TCS Indore",
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "dateOfBooking": "2025-08-06T15:00:00",
  "currentParcelStatus": "PICKED_UP"
}
```

## Available Parcel Statuses

The system supports the following parcel statuses:

| Status             | Description                                   |
| ------------------ | --------------------------------------------- |
| `NEW`              | Parcel has been created but not yet processed |
| `SCHEDULED`        | Parcel has been scheduled for pickup          |
| `BOOKED`           | Parcel has been confirmed and booked          |
| `ASSIGNED`         | Parcel has been assigned to a delivery agent  |
| `PICKED_UP`        | Parcel has been collected from the sender     |
| `IN_TRANSIT`       | Parcel is being transported to destination    |
| `OUT_FOR_DELIVERY` | Parcel is out for final delivery              |
| `DELIVERED`        | Parcel has been successfully delivered        |
| `CANCELLED`        | Booking has been cancelled                    |

## Data Fields Displayed

| Field                 | Description                  | Example                        |
| --------------------- | ---------------------------- | ------------------------------ |
| `bookingId`           | Unique booking identifier    | "BOOK12345"                    |
| `fullName`            | Customer's full name         | "Rahul Pase"                   |
| `address`             | Customer's address           | "TCS Indore"                   |
| `receiverName`        | Receiver's name              | "John Doe"                     |
| `receiverAddress`     | Receiver's address           | "123 Main Street, City, State" |
| `dateOfBooking`       | When the booking was created | "2025-08-06T15:00:00"          |
| `currentParcelStatus` | Current status of the parcel | "NEW"                          |

## Validation Rules

### Status Validation

1. **Valid Status Values**: Only predefined status values are accepted
2. **Case Insensitive**: Status values are case-insensitive (e.g., "picked_up" = "PICKED_UP")
3. **Required Field**: New parcel status is required

### Business Rules

1. **Officer Access**: Only officers can update delivery status
2. **Booking Existence**: Booking must exist in the system
3. **Data Integrity**: All booking information is preserved during updates

## Error Responses

### Booking Not Found

```json
{
  "error": "Booking not found with ID: BOOK12345"
}
```

### Invalid Status

```json
{
  "error": "Invalid parcel status: INVALID_STATUS. Valid statuses are: NEW, SCHEDULED, BOOKED, ASSIGNED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED"
}
```

### Unauthorized Access

```json
{
  "error": "Only officers can update delivery status"
}
```

## Implementation Details

### Database Updates

- Updates `parcel_status` field in `parcel_bookings` table
- Preserves all other booking information
- Maintains data integrity and relationships

### Default Status Logic

- **New Bookings**: All new bookings (customer or officer created) default to `NEW` status
- **Tracking Display**: When status is null, tracking displays `PENDING` instead of `UNKNOWN`

### Validation Process

1. Validate officer authentication and role
2. Check if booking exists
3. Validate new status (must be one of predefined values)
4. Update booking with new status
5. Return updated booking information

### Response Format

- Returns complete booking information after update
- Includes current status after update
- Maintains consistent data structure

## Usage Examples

### Web Application Integration

```javascript
// Example JavaScript for officer web application
async function getDeliveryStatusInfo(bookingId) {
  try {
    const response = await fetch(
      `/api/parcel/officer/delivery-status/${bookingId}`,
      {
        headers: {
          Authorization: `Bearer ${getOfficerJWTToken()}`,
        },
      }
    );
    const data = await response.json();
    displayDeliveryStatusInfo(data);
  } catch (error) {
    console.error("Failed to get delivery status info:", error);
  }
}

async function updateDeliveryStatus(bookingId, newStatus) {
  try {
    const response = await fetch(
      `/api/parcel/officer/delivery-status/${bookingId}`,
      {
        method: "PUT",
        headers: {
          Authorization: `Bearer ${getOfficerJWTToken()}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          newParcelStatus: newStatus,
        }),
      }
    );
    const data = await response.json();
    displayUpdatedStatus(data);
  } catch (error) {
    console.error("Failed to update delivery status:", error);
  }
}
```

### Complete Workflow Example

```javascript
// Complete workflow: Get status, update status, confirm changes
async function handleDeliveryStatusUpdate(bookingId) {
  // Step 1: Get current delivery status information
  const currentInfo = await getDeliveryStatusInfo(bookingId);

  // Step 2: Show status selection form
  const newStatus = prompt(
    "Select new status (NEW, SCHEDULED, BOOKED, ASSIGNED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED):"
  );

  // Step 3: Update status
  if (newStatus) {
    const updatedInfo = await updateDeliveryStatus(bookingId, newStatus);
    alert("Delivery status updated successfully!");
  }
}
```

## Status Flow Examples

### Standard Delivery Flow

```
NEW → SCHEDULED → BOOKED → ASSIGNED → PICKED_UP → IN_TRANSIT → OUT_FOR_DELIVERY → DELIVERED
```

### Express Delivery Flow

```
NEW → SCHEDULED → BOOKED → PICKED_UP → IN_TRANSIT → DELIVERED
```

### Cancelled Flow

```
NEW → CANCELLED
```

## Best Practices

1. **Status Progression**: Follow logical status progression when possible
2. **User Feedback**: Provide clear feedback for successful updates and errors
3. **Confirmation**: Ask for confirmation before updating status
4. **Audit Trail**: Log all status changes for audit purposes
5. **Customer Notification**: Consider notifying customers of status changes

## Security Features

### 1. Role-Based Access Control

- Only users with `OFFICER` role can access this feature
- JWT token validation ensures proper authentication

### 2. Data Validation

- Comprehensive validation of status values
- Prevents invalid status assignments
- Ensures data integrity

### 3. Error Handling

- Clear error messages for validation failures
- Proper HTTP status codes for different error types

## Tracking Status Improvement

### Before (UNKNOWN)

```json
{
  "parcelStatus": "UNKNOWN"
}
```

### After (PENDING)

```json
{
  "parcelStatus": "PENDING"
}
```

This improvement provides better user experience by showing a meaningful status instead of "UNKNOWN".

## Future Enhancements

1. **Status History**: Track status change history with timestamps
2. **Status Transitions**: Enforce valid status transitions
3. **Customer Notifications**: Automatic notifications for status changes
4. **Bulk Updates**: Update multiple parcels at once
5. **Status Templates**: Predefined status update templates
6. **Analytics**: Track status change patterns and delivery performance
