# Officer Booking Guide

## Overview

Officers can now book parcels for **walk-in customers** who visit the shop offline. This is designed for customers who don't have existing accounts and need immediate service.

## Use Case

- **Walk-in customers** visiting the shop
- **New customers** without existing accounts
- **Offline customers** who need immediate parcel booking
- **Customers** who prefer to book through an officer

## API Endpoint

`POST /api/parcel/officer/book`

## Request Format

### Standard Walk-in Customer Booking

```json
{
  "customerName": "Rahul Pase",
  "customerEmail": "rahulpase68@gmail.com",
  "customerMobile": "+918319566602",
  "customerAddress": "TCS Indore",
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "receiverPin": "123456",
  "receiverMobile": "+911234567890",
  "parcelWeightInGram": 1500,
  "parcelContentsDescription": "Books and clothes",
  "parcelDeliveryType": "EXPRESS",
  "parcelPackingPreference": "SPECIAL",
  "parcelPickupTime": "2025-08-06T15:00:00",
  "parcelDropoffTime": "2025-08-07T10:00:00"
}
```

## Required Fields

### Customer Details (All Required)

- `customerName` - Full name of the walk-in customer
- `customerEmail` - Valid email address
- `customerMobile` - International mobile number format (+country code)
- `customerAddress` - Complete address

### Parcel Details (All Required)

- `receiverName` - Name of the person receiving the parcel
- `receiverAddress` - Delivery address
- `receiverPin` - PIN code of delivery location
- `receiverMobile` - Mobile number of receiver
- `parcelWeightInGram` - Weight in grams (minimum 1)
- `parcelContentsDescription` - Description of parcel contents
- `parcelDeliveryType` - "EXPRESS" or "STANDARD"
- `parcelPackingPreference` - "SPECIAL" or "NORMAL"
- `parcelPickupTime` - Pickup date and time
- `parcelDropoffTime` - Expected delivery date and time

## Validation Rules

1. **Email Format**: Must be a valid email format (e.g., `user@domain.com`)

2. **Mobile Format**: Must be in international format starting with `+` followed by country code and number (e.g., `+911234567890`)

3. **All Fields**: All customer and parcel details are required

## Behavior

### When officer books for walk-in customer:

- System creates a new customer account automatically
- Generates a unique customer ID (e.g., CUST12345)
- Sets a default password (`Default@Password123`) with special character
- Creates the parcel booking for the new customer
- Returns booking details with customer information

### Customer Account Creation:

- Customer can later login using their email and the default password
- Customer can change their password after first login
- Customer ID is generated automatically and included in the response

## Response

The API returns the created booking with:

- All parcel details
- Customer information (including generated customer ID)
- Calculated service cost
- Booking ID

## Authentication

Only users with `OFFICER` role can access this endpoint. Include the JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## Example Response

```json
{
  "id": 1,
  "bookingId": "BOOK12345",
  "customer": {
    "id": 1,
    "customerId": "CUST67890",
    "customerName": "Rahul Pase",
    "email": "rahulpase68@gmail.com",
    "mobileNumber": "+918319566602",
    "address": "TCS Indore"
  },
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "receiverPin": "123456",
  "receiverMobile": "+911234567890",
  "parcelWeightInGram": 1500,
  "parcelContentsDescription": "Books and clothes",
  "parcelDeliveryType": "EXPRESS",
  "parcelPackingPreference": "SPECIAL",
  "parcelPickupTime": "2025-08-06T15:00:00",
  "parcelDropoffTime": "2025-08-07T10:00:00",
  "parcelServiceCost": 125.5,
  "bookedBy": "OFFICER"
}
```

---

# Password Management APIs

## Forgot Password

**Endpoint**: `POST /api/auth/forgot-password`

**Request**:

```json
{
  "customerId": "CUST12345"
}
```

**Response**:

```json
{
  "message": "Password reset instructions sent to your email",
  "customerId": "CUST12345"
}
```

## Reset Password

**Endpoint**: `POST /api/auth/reset-password`

**Request**:

```json
{
  "customerId": "CUST12345",
  "newPassword": "NewPassword@123",
  "confirmPassword": "NewPassword@123"
}
```

**Response**:

```json
{
  "message": "Password reset successful",
  "customerId": "CUST12345"
}
```

### Password Requirements

- Minimum 8 characters
- At least one uppercase letter (A-Z)
- At least one lowercase letter (a-z)
- At least one digit (0-9)
- At least one special character (@$!%\*?&)

### Default Password for Officer-Created Accounts

When officers create customer accounts, the default password is: `Default@Password123`
