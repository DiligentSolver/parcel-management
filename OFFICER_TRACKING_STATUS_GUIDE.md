# Officer Tracking Status Feature Guide

## Overview

The Officer Tracking Status feature allows officers to track any parcel status using a booking ID. Officers have access to comprehensive booking information from the entire system database, enabling them to provide customer support and manage parcel operations effectively.

## Feature Requirements

- **User Story**: As an officer, I want to track my package status based on booking ID
- **Data Access**: System should capture Booking ID from entire data and display comprehensive details
- **Data Fields**: Booking ID, FullName, Address, Rec_Name, Rec_Address, Date of Booking, Par_Status
- **Validation**: Proper validation and status messages to user

## API Endpoint

### Officer Tracking Status

**Endpoint**: `GET /api/parcel/officer/track/{bookingId}`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Allows officers to track any parcel in the system using booking ID

**Request**:

```
GET /api/parcel/officer/track/BOOK12345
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
  "customerEmail": "rahulpase68@gmail.com",
  "customerMobile": "+918319566602",
  "customerId": "CUST12345"
}
```

## Data Fields Displayed

| Field             | Description                  | Example                        |
| ----------------- | ---------------------------- | ------------------------------ |
| `bookingId`       | Unique booking identifier    | "BOOK12345"                    |
| `fullName`        | Customer's full name         | "Rahul Pase"                   |
| `address`         | Customer's address           | "TCS Indore"                   |
| `receiverName`    | Receiver's name              | "John Doe"                     |
| `receiverAddress` | Receiver's address           | "123 Main Street, City, State" |
| `dateOfBooking`   | When the booking was created | "2025-08-06T15:00:00"          |
| `parcelStatus`    | Current status of the parcel | "BOOKED"                       |
| `customerEmail`   | Customer's email address     | "rahulpase68@gmail.com"        |
| `customerMobile`  | Customer's mobile number     | "+918319566602"                |
| `customerId`      | Customer's unique ID         | "CUST12345"                    |

## Parcel Status Values

The system supports the following parcel statuses:

| Status             | Description                                  |
| ------------------ | -------------------------------------------- |
| `BOOKED`           | Parcel has been booked but not yet picked up |
| `PICKED_UP`        | Parcel has been collected from the sender    |
| `IN_TRANSIT`       | Parcel is being transported to destination   |
| `OUT_FOR_DELIVERY` | Parcel is out for final delivery             |
| `DELIVERED`        | Parcel has been successfully delivered       |
| `CANCELLED`        | Booking has been cancelled                   |

## Security Features

### 1. Role-Based Access Control

- Only users with `OFFICER` role can access this endpoint
- JWT token validation ensures proper authentication
- Officers have access to all bookings in the system

### 2. Comprehensive Data Access

- Officers can track any parcel regardless of customer ownership
- Full customer and receiver information is available
- Complete booking details for operational purposes

### 3. Validation and Error Handling

- Proper validation of booking ID format
- Clear error messages for invalid requests
- Status messages for successful operations

## Error Responses

### Booking Not Found

```json
{
  "error": "Booking not found with ID: BOOK12345"
}
```

### Unauthorized Access

```json
{
  "error": "Only officers can access this tracking feature"
}
```

### Invalid User

```json
{
  "error": "Invalid user"
}
```

## Implementation Details

### Database Access

- Officers can access the entire `parcel_bookings` table
- No customer ownership restrictions
- Full customer information retrieval

### Data Retrieval Process

1. Validate officer authentication and role
2. Search for booking by booking ID
3. Retrieve complete booking and customer information
4. Return comprehensive tracking details

### Response Format

- Structured JSON response with all required fields
- Consistent data format across all officer operations
- Additional customer information for support purposes

## Usage Examples

### Web Application Integration

```javascript
// Example JavaScript for officer web application
async function trackParcelAsOfficer(bookingId) {
  try {
    const response = await fetch(`/api/parcel/officer/track/${bookingId}`, {
      headers: {
        Authorization: `Bearer ${getOfficerJWTToken()}`,
      },
    });
    const data = await response.json();
    displayOfficerTrackingInfo(data);
  } catch (error) {
    console.error("Officer tracking failed:", error);
  }
}
```

### Customer Support Scenario

```javascript
// Example: Customer calls with booking ID, officer looks it up
function handleCustomerInquiry(bookingId) {
  trackParcelAsOfficer(bookingId)
    .then((trackingInfo) => {
      console.log("Customer:", trackingInfo.fullName);
      console.log("Status:", trackingInfo.parcelStatus);
      console.log("Receiver:", trackingInfo.receiverName);
      // Provide customer support based on tracking info
    })
    .catch((error) => {
      console.error("Unable to find booking:", error);
    });
}
```

## Best Practices

1. **Use for Customer Support**: Primary use case for handling customer inquiries
2. **Data Privacy**: Ensure proper access controls and audit trails
3. **Error Handling**: Provide clear feedback for invalid booking IDs
4. **Performance**: Consider caching for frequently accessed bookings
5. **Logging**: Log officer tracking activities for audit purposes

## Comparison with Customer Tracking

| Feature            | Customer Tracking        | Officer Tracking                 |
| ------------------ | ------------------------ | -------------------------------- |
| **Access Level**   | Own bookings only        | All bookings                     |
| **Authentication** | Customer JWT             | Officer JWT                      |
| **Data Fields**    | Limited customer info    | Complete information             |
| **Use Case**       | Self-service tracking    | Customer support                 |
| **Endpoint**       | `/api/parcel/track/{id}` | `/api/parcel/officer/track/{id}` |

## Future Enhancements

1. **Bulk Tracking**: Track multiple bookings at once
2. **Status Updates**: Allow officers to update parcel status
3. **Customer Communication**: Send notifications to customers
4. **Analytics**: Track officer usage patterns
5. **Advanced Search**: Search by customer name, phone, etc.
