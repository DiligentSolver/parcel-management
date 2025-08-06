# Tracking Status Feature Guide

## Overview

The Tracking Status feature allows customers to track their parcel status using their booking ID. This feature ensures that customers can only access their own booking information, maintaining data privacy and security.

## Feature Requirements

- **User Story**: As a customer, I want to track my package status based on booking ID
- **Security**: System should display details specific to the current user only
- **Data Fields**: Booking ID, Receiver Name, Receiver Address, Date of Booking, Parcel Status

## API Endpoints

### 1. Authenticated Tracking (Recommended)

**Endpoint**: `GET /api/parcel/track/{bookingId}`

**Authentication**: Required (JWT Token)

**Description**: Allows authenticated customers to track their own parcels

**Request**:

```
GET /api/parcel/track/BOOK12345
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
{
  "bookingId": "BOOK12345",
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "dateOfBooking": "2025-08-06T15:00:00",
  "parcelStatus": "BOOKED",
  "customerName": "Rahul Pase",
  "customerEmail": "rahulpase68@gmail.com",
  "customerMobile": "+918319566602",
  "customerAddress": "TCS Indore"
}
```

### 2. Public Tracking (Alternative)

**Endpoint**: `GET /api/parcel/track/public/{bookingId}?customerId={customerId}`

**Authentication**: Not required

**Description**: Allows tracking without authentication by providing customer ID

**Request**:

```
GET /api/parcel/track/public/BOOK12345?customerId=CUST12345
```

**Response**: Same as authenticated tracking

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

### 1. User Authentication

- Only authenticated customers can access their own bookings
- JWT token validation ensures user identity

### 2. Authorization

- Customers can only track their own parcels
- Officers can view all bookings but cannot use customer tracking endpoints

### 3. Data Privacy

- Booking information is filtered by customer ownership
- No cross-customer data access allowed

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
  "error": "You can only track your own bookings"
}
```

### Invalid User

```json
{
  "error": "Invalid user"
}
```

### Wrong Role

```json
{
  "error": "Only customers can track their parcels"
}
```

## Implementation Details

### Database Schema

- Added `parcel_status` field to `parcel_bookings` table
- Status is stored as enum: `BOOKED`, `PICKED_UP`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`

### Default Status

- All new bookings are created with status `BOOKED`
- Status can be updated by officers through separate management endpoints

### Data Fields Displayed

1. **Booking ID** - Unique identifier for the booking
2. **Receiver Name** - Name of the person receiving the parcel
3. **Receiver Address** - Delivery address
4. **Date of Booking** - When the booking was created (using pickup time)
5. **Parcel Status** - Current status of the parcel
6. **Customer Information** - Customer details for reference

## Usage Examples

### Web Application Integration

```javascript
// Example JavaScript for web application
async function trackParcel(bookingId) {
  try {
    const response = await fetch(`/api/parcel/track/${bookingId}`, {
      headers: {
        Authorization: `Bearer ${getJWTToken()}`,
      },
    });
    const data = await response.json();
    displayTrackingInfo(data);
  } catch (error) {
    console.error("Tracking failed:", error);
  }
}
```

### Mobile Application Integration

```java
// Example Java for Android application
public void trackParcel(String bookingId, String customerId) {
    String url = baseUrl + "/api/parcel/track/public/" + bookingId + "?customerId=" + customerId;
    // Make HTTP request and handle response
}
```

## Best Practices

1. **Use Authenticated Endpoint**: Prefer the authenticated endpoint for better security
2. **Handle Errors Gracefully**: Always handle error responses in your application
3. **Cache Results**: Consider caching tracking results for better performance
4. **Real-time Updates**: Implement polling or WebSocket for real-time status updates
5. **User Feedback**: Provide clear feedback to users about tracking status

## Future Enhancements

1. **Status History**: Track status change history with timestamps
2. **Notifications**: Send email/SMS notifications on status changes
3. **Estimated Delivery**: Show estimated delivery time
4. **Location Tracking**: Real-time location tracking during transit
5. **QR Code Tracking**: Generate QR codes for easy tracking
