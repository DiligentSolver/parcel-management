# Feedback System Guide

## Overview

The Feedback System allows customers to provide feedback and ratings for their delivered parcels, while officers can view all feedback from customers. This system helps maintain service quality and provides valuable insights for business improvement.

## Feature Requirements

### Customer Feedback

- **User Story**: As a customer, I should be able to give feedback to my delivered parcels
- **Restriction**: Feedback only available for delivered parcels
- **Input Fields**: Feedback description and rating (1-5 stars)
- **One-time Feedback**: Each customer can provide feedback only once per delivered parcel

### Officer Feedback View

- **User Story**: As an officer, I should be able to view feedback of all delivered parcels of all customers
- **Display Fields**: Order ID, Customer Name, Feedback Description, Rating, Date and Time
- **Access Level**: Officers can view all customer feedback

## API Endpoints

### 1. Add Feedback (Customer)

**Endpoint**: `POST /api/feedback/add`

**Authentication**: Required (JWT Token with CUSTOMER role)

**Description**: Allows customers to add feedback for their delivered parcels

**Request**:

```json
POST /api/feedback/add
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "bookingId": "BOOK12345",
  "rating": 5,
  "feedbackDescription": "Excellent service! The parcel was delivered on time and in perfect condition. Very satisfied with the service."
}
```

**Response**:

```json
{
  "id": 1,
  "bookingId": "BOOK12345",
  "customerName": "Rahul Pase",
  "customerEmail": "rahulpase68@gmail.com",
  "rating": 5,
  "feedbackDescription": "Excellent service! The parcel was delivered on time and in perfect condition. Very satisfied with the service.",
  "feedbackDate": "2025-08-07T16:30:00",
  "receiverName": "John Doe",
  "receiverAddress": "123 Main Street, City, State",
  "deliveryDate": "2025-08-07T10:00:00"
}
```

### 2. Get My Feedback (Customer)

**Endpoint**: `GET /api/feedback/my-feedback`

**Authentication**: Required (JWT Token with CUSTOMER role)

**Description**: Retrieves all feedback provided by the authenticated customer

**Request**:

```
GET /api/feedback/my-feedback
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
[
  {
    "id": 1,
    "bookingId": "BOOK12345",
    "customerName": "Rahul Pase",
    "customerEmail": "rahulpase68@gmail.com",
    "rating": 5,
    "feedbackDescription": "Excellent service! The parcel was delivered on time and in perfect condition.",
    "feedbackDate": "2025-08-07T16:30:00",
    "receiverName": "John Doe",
    "receiverAddress": "123 Main Street, City, State",
    "deliveryDate": "2025-08-07T10:00:00"
  }
]
```

### 3. View All Feedback (Officer)

**Endpoint**: `GET /api/feedback/officer/all`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Allows officers to view all feedback from all customers for delivered parcels

**Request**:

```
GET /api/feedback/officer/all
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
[
  {
    "orderId": "BOOK12345",
    "customerName": "Rahul Pase",
    "feedbackDescription": "Excellent service! The parcel was delivered on time and in perfect condition.",
    "rating": 5,
    "dateAndTime": "2025-08-07T16:30:00"
  },
  {
    "orderId": "BOOK12346",
    "customerName": "John Smith",
    "feedbackDescription": "Good service, but delivery was slightly delayed.",
    "rating": 4,
    "dateAndTime": "2025-08-07T18:45:00"
  }
]
```

## Data Fields

### Customer Add Feedback Request

| Field                 | Description               | Required | Validation     | Example              |
| --------------------- | ------------------------- | -------- | -------------- | -------------------- |
| `bookingId`           | Unique booking identifier | Yes      | Not blank      | "BOOK12345"          |
| `rating`              | Service rating            | Yes      | 1-5 integers   | 5                    |
| `feedbackDescription` | Detailed feedback         | No       | Max 1000 chars | "Excellent service!" |

### Customer Feedback Response

| Field                 | Description               | Example                        |
| --------------------- | ------------------------- | ------------------------------ |
| `id`                  | Feedback unique ID        | 1                              |
| `bookingId`           | Booking identifier        | "BOOK12345"                    |
| `customerName`        | Customer's name           | "Rahul Pase"                   |
| `customerEmail`       | Customer's email          | "rahulpase68@gmail.com"        |
| `rating`              | Service rating (1-5)      | 5                              |
| `feedbackDescription` | Feedback text             | "Excellent service!"           |
| `feedbackDate`        | When feedback was given   | "2025-08-07T16:30:00"          |
| `receiverName`        | Parcel receiver name      | "John Doe"                     |
| `receiverAddress`     | Delivery address          | "123 Main Street, City, State" |
| `deliveryDate`        | When parcel was delivered | "2025-08-07T10:00:00"          |

### Officer Feedback View Response

| Field                 | Description             | Example               |
| --------------------- | ----------------------- | --------------------- |
| `orderId`             | Booking identifier      | "BOOK12345"           |
| `customerName`        | Customer's name         | "Rahul Pase"          |
| `feedbackDescription` | Feedback text           | "Excellent service!"  |
| `rating`              | Service rating (1-5)    | 5                     |
| `dateAndTime`         | When feedback was given | "2025-08-07T16:30:00" |

## Validation Rules

### Customer Feedback Rules

1. **Delivered Parcels Only**: Feedback can only be provided for parcels with `DELIVERED` status
2. **Own Bookings Only**: Customers can only provide feedback for their own bookings
3. **One Feedback Per Booking**: Each customer can provide feedback only once per booking
4. **Rating Range**: Rating must be between 1 and 5 (inclusive)
5. **Description Length**: Feedback description cannot exceed 1000 characters

### Officer Access Rules

1. **Officer Role Required**: Only users with `OFFICER` role can view all feedback
2. **All Customer Feedback**: Officers can view feedback from all customers
3. **Delivered Parcels Only**: Only feedback for delivered parcels is shown

## Error Responses

### Booking Not Found

```json
{
  "error": "Booking not found with ID: BOOK12345"
}
```

### Unauthorized Access (Customer)

```json
{
  "error": "You can only provide feedback for your own bookings"
}
```

### Parcel Not Delivered

```json
{
  "error": "Feedback can only be provided for delivered parcels"
}
```

### Duplicate Feedback

```json
{
  "error": "Feedback has already been provided for this booking"
}
```

### Invalid Rating

```json
{
  "error": "Rating must be between 1 and 5"
}
```

### Role Validation

```json
{
  "error": "Only customers can provide feedback"
}
```

```json
{
  "error": "Only officers can view all feedback"
}
```

## Implementation Details

### Database Schema

- **Feedback Table**: Stores all feedback with relationships to bookings and customers
- **Foreign Keys**: Links to `parcel_bookings` and `users` tables
- **Constraints**: Unique constraint on (booking_id, customer_id) to prevent duplicate feedback

### Validation Process

1. **Authentication**: Verify user is logged in with valid JWT token
2. **Authorization**: Check user role (CUSTOMER for adding, OFFICER for viewing all)
3. **Booking Validation**: Verify booking exists and belongs to customer
4. **Status Check**: Ensure parcel is delivered before allowing feedback
5. **Duplicate Check**: Prevent multiple feedback for same booking
6. **Rating Validation**: Ensure rating is within valid range (1-5)

### Data Relationships

- **Feedback → Booking**: Many-to-one relationship
- **Feedback → Customer**: Many-to-one relationship
- **Automatic Timestamps**: Creation and feedback dates are automatically set

## Usage Examples

### Web Application Integration

```javascript
// Add feedback (Customer)
async function addFeedback(bookingId, rating, description) {
  try {
    const response = await fetch("/api/feedback/add", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${getCustomerJWTToken()}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        bookingId: bookingId,
        rating: rating,
        feedbackDescription: description,
      }),
    });
    const data = await response.json();
    displayFeedbackSuccess(data);
  } catch (error) {
    console.error("Failed to add feedback:", error);
  }
}

// Get customer's own feedback
async function getMyFeedback() {
  try {
    const response = await fetch("/api/feedback/my-feedback", {
      headers: {
        Authorization: `Bearer ${getCustomerJWTToken()}`,
      },
    });
    const feedbackList = await response.json();
    displayCustomerFeedback(feedbackList);
  } catch (error) {
    console.error("Failed to retrieve feedback:", error);
  }
}

// View all feedback (Officer)
async function getAllFeedback() {
  try {
    const response = await fetch("/api/feedback/officer/all", {
      headers: {
        Authorization: `Bearer ${getOfficerJWTToken()}`,
      },
    });
    const feedbackList = await response.json();
    displayAllFeedback(feedbackList);
  } catch (error) {
    console.error("Failed to retrieve all feedback:", error);
  }
}

// Display feedback form for delivered parcels
function displayFeedbackForm(bookingId) {
  const form = `
        <div class="feedback-form">
            <h3>Provide Feedback for Order ${bookingId}</h3>
            <div class="rating-section">
                <label>Rating (1-5 stars):</label>
                <select id="rating-${bookingId}">
                    <option value="1">1 Star</option>
                    <option value="2">2 Stars</option>
                    <option value="3">3 Stars</option>
                    <option value="4">4 Stars</option>
                    <option value="5">5 Stars</option>
                </select>
            </div>
            <div class="description-section">
                <label>Feedback Description:</label>
                <textarea id="description-${bookingId}" maxlength="1000" 
                    placeholder="Please share your experience with our service..."></textarea>
            </div>
            <button onclick="submitFeedback('${bookingId}')">Submit Feedback</button>
        </div>
    `;
  document.getElementById("feedback-container").innerHTML = form;
}

// Submit feedback
async function submitFeedback(bookingId) {
  const rating = document.getElementById(`rating-${bookingId}`).value;
  const description = document.getElementById(`description-${bookingId}`).value;

  await addFeedback(bookingId, parseInt(rating), description);
}
```

### Officer Feedback Dashboard

```javascript
// Officer feedback dashboard
async function loadOfficerFeedbackDashboard() {
  const feedbackList = await getAllFeedback();

  const dashboard = `
        <div class="feedback-dashboard">
            <h2>Customer Feedback Dashboard</h2>
            <div class="feedback-stats">
                <p>Total Feedback: ${feedbackList.length}</p>
                <p>Average Rating: ${calculateAverageRating(feedbackList)}</p>
            </div>
            <table class="feedback-table">
                <thead>
                    <tr>
                        <th>Order ID</th>
                        <th>Customer Name</th>
                        <th>Rating</th>
                        <th>Feedback</th>
                        <th>Date & Time</th>
                    </tr>
                </thead>
                <tbody>
                    ${feedbackList
                      .map(
                        (feedback) => `
                        <tr>
                            <td>${feedback.orderId}</td>
                            <td>${feedback.customerName}</td>
                            <td>${renderStars(feedback.rating)}</td>
                            <td>${feedback.feedbackDescription}</td>
                            <td>${formatDateTime(feedback.dateAndTime)}</td>
                        </tr>
                    `
                      )
                      .join("")}
                </tbody>
            </table>
        </div>
    `;

  document.getElementById("officer-dashboard").innerHTML = dashboard;
}

function calculateAverageRating(feedbackList) {
  if (feedbackList.length === 0) return 0;
  const total = feedbackList.reduce(
    (sum, feedback) => sum + feedback.rating,
    0
  );
  return (total / feedbackList.length).toFixed(1);
}

function renderStars(rating) {
  return "★".repeat(rating) + "☆".repeat(5 - rating);
}
```

## Security Features

### 1. Role-Based Access Control

- **Customer Access**: Can only add feedback for own delivered parcels
- **Officer Access**: Can view all customer feedback
- **JWT Validation**: All requests require valid authentication tokens

### 2. Data Validation

- **Ownership Verification**: Customers can only provide feedback for their own bookings
- **Status Verification**: Feedback only allowed for delivered parcels
- **Duplicate Prevention**: One feedback per booking per customer

### 3. Input Validation

- **Rating Range**: Enforced 1-5 rating scale
- **Text Length**: Description limited to 1000 characters
- **Required Fields**: Booking ID and rating are mandatory

## Best Practices

1. **User Experience**: Show feedback option only for delivered parcels
2. **Clear Instructions**: Provide clear guidance on rating scale
3. **Character Counter**: Show remaining characters for feedback description
4. **Confirmation**: Show success message after feedback submission
5. **Feedback Display**: Use star ratings for visual appeal

## Future Enhancements

1. **Feedback Categories**: Add specific categories (delivery speed, packaging, etc.)
2. **Photo Upload**: Allow customers to upload photos with feedback
3. **Response System**: Allow officers to respond to customer feedback
4. **Analytics Dashboard**: Advanced analytics and reporting for officers
5. **Email Notifications**: Notify relevant parties when feedback is submitted
6. **Feedback Moderation**: System to moderate inappropriate feedback
7. **Rating Trends**: Track rating trends over time
8. **Customer Satisfaction Metrics**: Generate satisfaction reports
