# Pickup and Drop Update Feature Guide

## Overview

The Pickup and Drop Update feature allows officers to update pickup and drop-off dates and times for parcels based on booking ID. This feature provides a comprehensive view of booking details and enables officers to modify scheduling as needed.

## Feature Requirements

- **User Story**: As an officer, I should be able to update the Pickup and Drop date and time based on booking ID
- **Data Display**: System should capture Booking ID and display corresponding data
- **Data Fields**: Booking ID, FullName, Address, Rec_Name, Rec_Address, Date of Booking, Par_Status, Par_PickupTime, Par_DropoffTime
- **Update Functionality**: Officer should get an option to add new pickup and drop date and time

## API Endpoints

### 1. Get Pickup/Drop Update Information

**Endpoint**: `GET /api/parcel/officer/pickup-drop/{bookingId}`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Retrieves booking details for pickup and drop update

**Request**:

```
GET /api/parcel/officer/pickup-drop/BOOK12345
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
  "parcelStatus": "BOOKED",
  "currentPickupTime": "2025-08-06T15:00:00",
  "currentDropoffTime": "2025-08-07T10:00:00"
}
```

### 2. Update Pickup/Drop Times

**Endpoint**: `PUT /api/parcel/officer/pickup-drop/{bookingId}`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Updates pickup and drop-off times for a booking

**Request**:

```json
PUT /api/parcel/officer/pickup-drop/BOOK12345
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "newPickupTime": "2025-08-08T14:00:00",
  "newDropoffTime": "2025-08-09T12:00:00"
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
  "dateOfBooking": "2025-08-08T14:00:00",
  "parcelStatus": "BOOKED",
  "currentPickupTime": "2025-08-08T14:00:00",
  "currentDropoffTime": "2025-08-09T12:00:00"
}
```

## Data Fields Displayed

| Field                | Description                  | Example                        |
| -------------------- | ---------------------------- | ------------------------------ |
| `bookingId`          | Unique booking identifier    | "BOOK12345"                    |
| `fullName`           | Customer's full name         | "Rahul Pase"                   |
| `address`            | Customer's address           | "TCS Indore"                   |
| `receiverName`       | Receiver's name              | "John Doe"                     |
| `receiverAddress`    | Receiver's address           | "123 Main Street, City, State" |
| `dateOfBooking`      | When the booking was created | "2025-08-06T15:00:00"          |
| `parcelStatus`       | Current status of the parcel | "BOOKED"                       |
| `currentPickupTime`  | Current pickup time          | "2025-08-06T15:00:00"          |
| `currentDropoffTime` | Current drop-off time        | "2025-08-07T10:00:00"          |

## Validation Rules

### Time Validation

1. **Future Dates**: New pickup and drop-off times must be in the future
2. **Logical Order**: Drop-off time cannot be before pickup time
3. **Required Fields**: Both new pickup and drop-off times are required

### Business Rules

1. **Officer Access**: Only officers can update pickup and drop times
2. **Booking Existence**: Booking must exist in the system
3. **Data Integrity**: All booking information is preserved during updates

## Error Responses

### Booking Not Found

```json
{
  "error": "Booking not found with ID: BOOK12345"
}
```

### Invalid Times

```json
{
  "error": "New pickup time cannot be in the past"
}
```

```json
{
  "error": "Drop-off time cannot be before pickup time"
}
```

### Unauthorized Access

```json
{
  "error": "Only officers can update pickup and drop times"
}
```

## Implementation Details

### Database Updates

- Updates `parcel_pickup_time` and `parcel_dropoff_time` fields in `parcel_bookings` table
- Preserves all other booking information
- Maintains data integrity and relationships

### Validation Process

1. Validate officer authentication and role
2. Check if booking exists
3. Validate new times (future dates, logical order)
4. Update booking with new times
5. Return updated booking information

### Response Format

- Returns complete booking information after update
- Includes both current and updated times
- Maintains consistent data structure

## Usage Examples

### Web Application Integration

```javascript
// Example JavaScript for officer web application
async function getPickupDropInfo(bookingId) {
  try {
    const response = await fetch(
      `/api/parcel/officer/pickup-drop/${bookingId}`,
      {
        headers: {
          Authorization: `Bearer ${getOfficerJWTToken()}`,
        },
      }
    );
    const data = await response.json();
    displayPickupDropInfo(data);
  } catch (error) {
    console.error("Failed to get pickup/drop info:", error);
  }
}

async function updatePickupDropTimes(bookingId, newPickupTime, newDropoffTime) {
  try {
    const response = await fetch(
      `/api/parcel/officer/pickup-drop/${bookingId}`,
      {
        method: "PUT",
        headers: {
          Authorization: `Bearer ${getOfficerJWTToken()}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          newPickupTime: newPickupTime,
          newDropoffTime: newDropoffTime,
        }),
      }
    );
    const data = await response.json();
    displayUpdatedInfo(data);
  } catch (error) {
    console.error("Failed to update pickup/drop times:", error);
  }
}
```

### Complete Workflow Example

```javascript
// Complete workflow: Get info, update times, confirm changes
async function handlePickupDropUpdate(bookingId) {
  // Step 1: Get current booking information
  const currentInfo = await getPickupDropInfo(bookingId);

  // Step 2: Show form for new times
  const newPickupTime = prompt("Enter new pickup time (YYYY-MM-DDTHH:mm:ss):");
  const newDropoffTime = prompt(
    "Enter new drop-off time (YYYY-MM-DDTHH:mm:ss):"
  );

  // Step 3: Update times
  if (newPickupTime && newDropoffTime) {
    const updatedInfo = await updatePickupDropTimes(
      bookingId,
      newPickupTime,
      newDropoffTime
    );
    alert("Pickup and drop times updated successfully!");
  }
}
```

## Best Practices

1. **Validate Input**: Always validate date/time inputs on the frontend
2. **User Feedback**: Provide clear feedback for successful updates and errors
3. **Confirmation**: Ask for confirmation before updating times
4. **Audit Trail**: Log all pickup/drop time changes for audit purposes
5. **Customer Notification**: Consider notifying customers of schedule changes

## Security Features

### 1. Role-Based Access Control

- Only users with `OFFICER` role can access this feature
- JWT token validation ensures proper authentication

### 2. Data Validation

- Comprehensive validation of new times
- Prevents invalid date/time combinations
- Ensures data integrity

### 3. Error Handling

- Clear error messages for validation failures
- Proper HTTP status codes for different error types

## Future Enhancements

1. **Bulk Updates**: Update multiple bookings at once
2. **Schedule Conflicts**: Check for delivery vehicle availability
3. **Customer Notifications**: Automatic notifications for schedule changes
4. **Time Slots**: Predefined time slots for pickup/drop
5. **Calendar Integration**: Integration with delivery calendar
6. **Status Updates**: Automatic status updates based on new times
