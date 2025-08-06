# Payment and Invoice System Guide

## Overview

The Payment and Invoice System allows customers to pay for their parcel bookings using credit/debit cards and generate invoices for successful payments. The system uses simulated payment processing with predefined test cards for demonstration purposes.

## Feature Requirements

### Payment Processing

- **User Story**: As a customer, I should be able to pay for the parcel
- **Card Validation**: 16-digit card numbers with expiry date and CVV validation
- **Test Cards**: 4 hardcoded valid cards for successful payment simulation
- **Real-time Simulation**: Immediate payment processing response
- **Security**: Card number masking and secure payment handling

### Invoice Generation

- **User Story**: As a user, I should be able to generate invoice for the booking based on booking ID
- **Post-Payment**: Invoice generation only after successful payment
- **Comprehensive Data**: All booking, payment, and customer details
- **Frontend Integration**: JSON data for frontend invoice generation and download

## API Endpoints

### 1. Process Payment

**Endpoint**: `POST /api/payment/process`

**Authentication**: Required (JWT Token with CUSTOMER role)

**Description**: Processes payment for a parcel booking using card details

**Request**:

```json
POST /api/payment/process
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "bookingId": "BOOK12345",
  "cardNumber": "4111111111111111",
  "expiryDate": "12/25",
  "cvv": "123",
  "cardHolderName": "Rahul Pase"
}
```

**Response (Success)**:

```json
{
  "paymentId": "PAY12345678",
  "transactionId": "TXN123456789012",
  "bookingId": "BOOK12345",
  "amount": 125.5,
  "paymentStatus": "SUCCESS",
  "cardHolderName": "Rahul Pase",
  "maskedCardNumber": "**** **** **** 1111",
  "paymentTime": "2025-08-07T14:30:00",
  "message": "Payment processed successfully! Your booking is confirmed."
}
```

**Response (Failed)**:

```json
{
  "paymentStatus": "FAILED",
  "bookingId": "BOOK12345",
  "cardHolderName": "Rahul Pase",
  "maskedCardNumber": "**** **** **** 9999",
  "paymentTime": "2025-08-07T14:30:00",
  "message": "Payment failed. Please check your card details and try again."
}
```

### 2. Generate Invoice

**Endpoint**: `GET /api/payment/invoice/{bookingId}`

**Authentication**: Required (JWT Token with CUSTOMER role)

**Description**: Generates comprehensive invoice data for successful payments

**Request**:

```
GET /api/payment/invoice/BOOK12345
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
{
  "bookingId": "BOOK12345",
  "paymentId": "PAY12345678",
  "transactionId": "TXN123456789012",
  "invoiceNumber": "INV-12345-87654321",
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "receiverPin": "123456",
  "receiverMobile": "+1234567890",
  "parcelWeightInGram": 500,
  "parcelContentsDescription": "Books and documents",
  "parcelDeliveryType": "EXPRESS",
  "parcelPackingPreference": "STANDARD",
  "parcelPickupTime": "2025-08-07T10:00:00",
  "parcelDropoffTime": "2025-08-07T18:00:00",
  "parcelServiceCost": 125.5,
  "parcelPaymentTime": "2025-08-07T14:30:00",
  "customerName": "Rahul Pase",
  "customerEmail": "rahulpase68@gmail.com",
  "customerMobile": "+9876543210",
  "customerAddress": "456 Customer Street, Customer City",
  "customerId": "CUST001",
  "paymentStatus": "SUCCESS",
  "cardHolderName": "Rahul Pase",
  "maskedCardNumber": "**** **** **** 1111",
  "paymentDate": "2025-08-07T14:30:00",
  "invoiceGeneratedDate": "2025-08-07T14:35:00",
  "invoiceStatus": "GENERATED"
}
```

### 3. Get Test Cards

**Endpoint**: `GET /api/payment/test-cards`

**Authentication**: Not Required (Public endpoint)

**Description**: Returns valid test card numbers for payment simulation

**Request**:

```
GET /api/payment/test-cards
```

**Response**:

```json
{
  "message": "Valid test cards for payment simulation",
  "testCards": [
    {
      "number": "4111111111111111",
      "type": "Visa",
      "cvv": "123",
      "expiry": "12/25"
    },
    {
      "number": "5555555555554444",
      "type": "Mastercard",
      "cvv": "456",
      "expiry": "11/26"
    },
    {
      "number": "3782822463100005",
      "type": "American Express",
      "cvv": "1234",
      "expiry": "10/27"
    },
    {
      "number": "6011111111111117",
      "type": "Discover",
      "cvv": "789",
      "expiry": "09/28"
    }
  ],
  "note": "Use any of these card numbers with valid expiry dates and CVV for successful payment simulation"
}
```

## Data Fields

### Payment Request Fields

| Field            | Description             | Required | Validation        | Example            |
| ---------------- | ----------------------- | -------- | ----------------- | ------------------ |
| `bookingId`      | Booking identifier      | Yes      | Not blank         | "BOOK12345"        |
| `cardNumber`     | 16-digit card number    | Yes      | Exactly 16 digits | "4111111111111111" |
| `expiryDate`     | Card expiry date        | Yes      | MM/YY format      | "12/25"            |
| `cvv`            | Card verification value | Yes      | 3-4 digits        | "123"              |
| `cardHolderName` | Name on card            | Yes      | 2-50 characters   | "Rahul Pase"       |

### Payment Response Fields

| Field              | Description                | Example                           |
| ------------------ | -------------------------- | --------------------------------- |
| `paymentId`        | Unique payment ID          | "PAY12345678"                     |
| `transactionId`    | Unique transaction ID      | "TXN123456789012"                 |
| `bookingId`        | Booking identifier         | "BOOK12345"                       |
| `amount`           | Payment amount             | 125.50                            |
| `paymentStatus`    | Payment result             | "SUCCESS" or "FAILED"             |
| `cardHolderName`   | Name on card               | "Rahul Pase"                      |
| `maskedCardNumber` | Masked card number         | "\***\* \*\*** \*\*\*\* 1111"     |
| `paymentTime`      | When payment was processed | "2025-08-07T14:30:00"             |
| `message`          | Payment result message     | "Payment processed successfully!" |

### Invoice Fields

| Field                       | Description              | Example                        |
| --------------------------- | ------------------------ | ------------------------------ |
| `bookingId`                 | Booking identifier       | "BOOK12345"                    |
| `paymentId`                 | Payment identifier       | "PAY12345678"                  |
| `transactionId`             | Transaction identifier   | "TXN123456789012"              |
| `invoiceNumber`             | Generated invoice number | "INV-12345-87654321"           |
| `receiverName`              | Parcel receiver name     | "John Doe"                     |
| `receiverAddress`           | Delivery address         | "123 Main Street, City, State" |
| `receiverPin`               | Delivery PIN code        | "123456"                       |
| `receiverMobile`            | Receiver phone number    | "+1234567890"                  |
| `parcelWeightInGram`        | Parcel weight            | 500                            |
| `parcelContentsDescription` | Contents description     | "Books and documents"          |
| `parcelDeliveryType`        | Delivery type            | "EXPRESS"                      |
| `parcelPackingPreference`   | Packing preference       | "STANDARD"                     |
| `parcelPickupTime`          | Pickup time              | "2025-08-07T10:00:00"          |
| `parcelDropoffTime`         | Drop-off time            | "2025-08-07T18:00:00"          |
| `parcelServiceCost`         | Service cost             | 125.50                         |
| `parcelPaymentTime`         | Payment time             | "2025-08-07T14:30:00"          |
| `customerName`              | Customer name            | "Rahul Pase"                   |
| `customerEmail`             | Customer email           | "rahulpase68@gmail.com"        |
| `customerMobile`            | Customer phone           | "+9876543210"                  |
| `customerAddress`           | Customer address         | "456 Customer Street"          |
| `customerId`                | Customer ID              | "CUST001"                      |
| `paymentStatus`             | Payment status           | "SUCCESS"                      |
| `cardHolderName`            | Cardholder name          | "Rahul Pase"                   |
| `maskedCardNumber`          | Masked card number       | "\***\* \*\*** \*\*\*\* 1111"  |
| `paymentDate`               | Payment date             | "2025-08-07T14:30:00"          |
| `invoiceGeneratedDate`      | Invoice generation date  | "2025-08-07T14:35:00"          |
| `invoiceStatus`             | Invoice status           | "GENERATED"                    |

## Validation Rules

### Payment Validation

1. **Card Number**: Must be exactly 16 digits
2. **Expiry Date**: Must be in MM/YY format and not expired
3. **CVV**: Must be 3-4 digits
4. **Cardholder Name**: Must be 2-50 characters
5. **Booking Ownership**: Customer can only pay for own bookings
6. **Single Payment**: One successful payment per booking
7. **Test Card Validation**: Only predefined test cards are accepted

### Invoice Generation Rules

1. **Successful Payment**: Invoice only for successful payments
2. **Booking Ownership**: Customer can only generate invoice for own bookings
3. **Payment Existence**: Payment must exist for the booking

## Test Cards for Simulation

### Valid Test Cards

| Card Type        | Number           | CVV  | Expiry | Result  |
| ---------------- | ---------------- | ---- | ------ | ------- |
| Visa             | 4111111111111111 | 123  | 12/25  | SUCCESS |
| Mastercard       | 5555555555554444 | 456  | 11/26  | SUCCESS |
| American Express | 3782822463100005 | 1234 | 10/27  | SUCCESS |
| Discover         | 6011111111111117 | 789  | 09/28  | SUCCESS |

### Invalid Cards

Any card number not in the above list will result in payment failure.

## Error Responses

### Payment Errors

#### Invalid Card Number

```json
{
  "error": "Card number must be exactly 16 digits"
}
```

#### Expired Card

```json
{
  "paymentStatus": "FAILED",
  "message": "Card has expired or invalid expiry date"
}
```

#### Invalid Test Card

```json
{
  "paymentStatus": "FAILED",
  "message": "Payment failed. Please check your card details and try again."
}
```

#### Duplicate Payment

```json
{
  "error": "Payment has already been completed for this booking"
}
```

#### Booking Not Found

```json
{
  "error": "Booking not found with ID: BOOK12345"
}
```

#### Unauthorized Access

```json
{
  "error": "You can only make payment for your own bookings"
}
```

### Invoice Errors

#### Payment Not Found

```json
{
  "error": "Payment not found for booking ID: BOOK12345"
}
```

#### Payment Not Successful

```json
{
  "error": "Invoice can only be generated for successful payments"
}
```

#### Unauthorized Invoice Access

```json
{
  "error": "You can only generate invoice for your own bookings"
}
```

## Implementation Details

### Payment Processing Flow

1. **Validation**: Validate card details format and expiry
2. **Authorization**: Check booking ownership
3. **Duplicate Check**: Prevent duplicate payments
4. **Test Card Validation**: Check against hardcoded valid cards
5. **Payment Creation**: Create payment record with status
6. **Booking Update**: Update booking status to BOOKED on success
7. **Response Generation**: Return payment result

### Invoice Generation Flow

1. **Authentication**: Verify customer identity
2. **Booking Validation**: Check booking exists and belongs to customer
3. **Payment Validation**: Ensure successful payment exists
4. **Data Compilation**: Gather all booking, payment, and customer data
5. **Invoice Creation**: Generate invoice with unique invoice number
6. **Response**: Return comprehensive invoice data

### Security Features

1. **Card Number Masking**: Only last 4 digits stored/displayed
2. **No CVV Storage**: CVV never stored in database
3. **JWT Authentication**: All endpoints require valid tokens
4. **Ownership Validation**: Users can only access own data
5. **Input Validation**: Comprehensive validation on all inputs

## Usage Examples

### Frontend Payment Integration

```javascript
// Process payment
async function processPayment(bookingId, cardDetails) {
  try {
    const response = await fetch("/api/payment/process", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${getCustomerJWTToken()}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        bookingId: bookingId,
        cardNumber: cardDetails.cardNumber,
        expiryDate: cardDetails.expiryDate,
        cvv: cardDetails.cvv,
        cardHolderName: cardDetails.cardHolderName,
      }),
    });

    const result = await response.json();

    if (result.paymentStatus === "SUCCESS") {
      showPaymentSuccess(result);
    } else {
      showPaymentError(result.message);
    }

    return result;
  } catch (error) {
    console.error("Payment failed:", error);
    showPaymentError("Payment processing failed. Please try again.");
  }
}

// Generate and download invoice
async function generateInvoice(bookingId) {
  try {
    const response = await fetch(`/api/payment/invoice/${bookingId}`, {
      headers: {
        Authorization: `Bearer ${getCustomerJWTToken()}`,
      },
    });

    const invoiceData = await response.json();

    // Use the invoice data to generate PDF or display invoice
    generateInvoicePDF(invoiceData);

    return invoiceData;
  } catch (error) {
    console.error("Invoice generation failed:", error);
  }
}

// Payment form validation
function validatePaymentForm(cardDetails) {
  const errors = [];

  // Card number validation
  if (!/^\d{16}$/.test(cardDetails.cardNumber)) {
    errors.push("Card number must be exactly 16 digits");
  }

  // Expiry date validation
  if (!/^(0[1-9]|1[0-2])\/\d{2}$/.test(cardDetails.expiryDate)) {
    errors.push("Expiry date must be in MM/YY format");
  }

  // CVV validation
  if (!/^\d{3,4}$/.test(cardDetails.cvv)) {
    errors.push("CVV must be 3 or 4 digits");
  }

  // Cardholder name validation
  if (
    cardDetails.cardHolderName.length < 2 ||
    cardDetails.cardHolderName.length > 50
  ) {
    errors.push("Cardholder name must be between 2 and 50 characters");
  }

  return errors;
}

// Payment confirmation dialog
function showPaymentConfirmation(bookingDetails, amount) {
  const confirmationDialog = `
        <div class="payment-confirmation">
            <h3>Confirm Payment</h3>
            <p><strong>Booking ID:</strong> ${bookingDetails.bookingId}</p>
            <p><strong>Amount:</strong> ₹${amount.toFixed(2)}</p>
            <p><strong>Receiver:</strong> ${bookingDetails.receiverName}</p>
            <p><strong>Address:</strong> ${bookingDetails.receiverAddress}</p>
            <div class="confirmation-buttons">
                <button onclick="confirmPayment()" class="btn-confirm">Confirm Payment</button>
                <button onclick="cancelPayment()" class="btn-cancel">Cancel</button>
            </div>
        </div>
    `;

  document.getElementById("confirmation-modal").innerHTML = confirmationDialog;
  document.getElementById("confirmation-modal").style.display = "block";
}

// Load test cards for development
async function loadTestCards() {
  try {
    const response = await fetch("/api/payment/test-cards");
    const data = await response.json();

    displayTestCards(data.testCards);
  } catch (error) {
    console.error("Failed to load test cards:", error);
  }
}

function displayTestCards(testCards) {
  const testCardsHtml = testCards
    .map(
      (card) => `
        <div class="test-card" onclick="fillTestCard('${card.number}', '${
        card.expiry
      }', '${card.cvv}')">
            <h4>${card.type}</h4>
            <p>**** **** **** ${card.number.slice(-4)}</p>
            <p>Expires: ${card.expiry}</p>
        </div>
    `
    )
    .join("");

  document.getElementById("test-cards").innerHTML = testCardsHtml;
}

function fillTestCard(cardNumber, expiry, cvv) {
  document.getElementById("cardNumber").value = cardNumber;
  document.getElementById("expiryDate").value = expiry;
  document.getElementById("cvv").value = cvv;
}
```

### Invoice PDF Generation Example

```javascript
// Generate PDF invoice using the invoice data
function generateInvoicePDF(invoiceData) {
  // Using a library like jsPDF or similar
  const { jsPDF } = window.jspdf;
  const doc = new jsPDF();

  // Header
  doc.setFontSize(20);
  doc.text("PARCEL SERVICE INVOICE", 20, 20);

  // Invoice details
  doc.setFontSize(12);
  doc.text(`Invoice Number: ${invoiceData.invoiceNumber}`, 20, 40);
  doc.text(`Booking ID: ${invoiceData.bookingId}`, 20, 50);
  doc.text(`Payment ID: ${invoiceData.paymentId}`, 20, 60);
  doc.text(`Transaction ID: ${invoiceData.transactionId}`, 20, 70);

  // Customer details
  doc.text("CUSTOMER DETAILS:", 20, 90);
  doc.text(`Name: ${invoiceData.customerName}`, 20, 100);
  doc.text(`Email: ${invoiceData.customerEmail}`, 20, 110);
  doc.text(`Mobile: ${invoiceData.customerMobile}`, 20, 120);
  doc.text(`Address: ${invoiceData.customerAddress}`, 20, 130);

  // Receiver details
  doc.text("RECEIVER DETAILS:", 20, 150);
  doc.text(`Name: ${invoiceData.receiverName}`, 20, 160);
  doc.text(`Address: ${invoiceData.receiverAddress}`, 20, 170);
  doc.text(`PIN: ${invoiceData.receiverPin}`, 20, 180);
  doc.text(`Mobile: ${invoiceData.receiverMobile}`, 20, 190);

  // Parcel details
  doc.text("PARCEL DETAILS:", 20, 210);
  doc.text(`Weight: ${invoiceData.parcelWeightInGram}g`, 20, 220);
  doc.text(`Contents: ${invoiceData.parcelContentsDescription}`, 20, 230);
  doc.text(`Delivery Type: ${invoiceData.parcelDeliveryType}`, 20, 240);
  doc.text(`Packing: ${invoiceData.parcelPackingPreference}`, 20, 250);

  // Payment details
  doc.text("PAYMENT DETAILS:", 20, 270);
  doc.text(`Amount: ₹${invoiceData.parcelServiceCost}`, 20, 280);
  doc.text(`Payment Status: ${invoiceData.paymentStatus}`, 20, 290);
  doc.text(
    `Payment Date: ${new Date(invoiceData.paymentDate).toLocaleString()}`,
    20,
    300
  );
  doc.text(`Card: ${invoiceData.maskedCardNumber}`, 20, 310);

  // Save the PDF
  doc.save(`Invoice-${invoiceData.invoiceNumber}.pdf`);
}
```

## Best Practices

1. **Frontend Validation**: Always validate card details on frontend before submission
2. **Confirmation Dialog**: Show payment confirmation before processing
3. **Error Handling**: Provide clear error messages for all failure scenarios
4. **Test Cards Display**: Show available test cards for development/demo
5. **Invoice Download**: Generate and download invoices immediately after successful payment
6. **Security**: Never log or display full card numbers
7. **User Experience**: Show payment processing indicators and success/failure messages

## Future Enhancements

1. **Real Payment Gateway**: Integration with actual payment processors
2. **Multiple Payment Methods**: Support for UPI, net banking, wallets
3. **Partial Payments**: Support for advance payments and COD
4. **Payment History**: Comprehensive payment history for customers
5. **Refund Processing**: Automated refund processing for cancellations
6. **Invoice Templates**: Multiple invoice template options
7. **Email Invoices**: Automatic email delivery of invoices
8. **Tax Calculations**: Dynamic tax calculation based on location
9. **Currency Support**: Multi-currency payment support
10. **Payment Analytics**: Dashboard for payment analytics and reporting
