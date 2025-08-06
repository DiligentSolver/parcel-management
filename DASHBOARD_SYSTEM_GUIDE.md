# Dashboard System Guide

## Overview

The Dashboard System provides comprehensive home screens for both customers and officers, displaying relevant statistics, recent activities, and quick action menus. The system automatically adapts the dashboard content based on user roles and provides real-time data for better user experience.

## Feature Requirements

### Customer Home (Web)

- **User Story**: As a customer, I should be able to see the Menus corresponding to my Role
- **Welcome Message**: Personalized welcome message upon successful login
- **Menu Options**: Home, Booking Service, Tracking, Previous Booking, Contact Support, Logout
- **Dashboard Data**: Statistics, recent bookings, and quick actions

### Officer Home (Web)

- **User Story**: As an Officer, I need to see the Menus correspond to my Role
- **Welcome Message**: Personalized welcome message upon successful login
- **Menu Options**: Home, Tracking, Delivery Status, Pickup Scheduling, View All Bookings, Logout
- **System Overview**: Comprehensive statistics and management actions

## API Endpoints

### 1. Customer Dashboard

**Endpoint**: `GET /api/dashboard/customer`

**Authentication**: Required (JWT Token with CUSTOMER role)

**Description**: Returns comprehensive customer dashboard data

**Request**:

```
GET /api/dashboard/customer
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
{
  "welcomeMessage": "Welcome back, Rahul Pase!",
  "customerName": "Rahul Pase",
  "customerEmail": "rahulpase68@gmail.com",
  "customerId": "CUST001",
  "stats": {
    "totalBookings": 5,
    "activeBookings": 2,
    "completedBookings": 3,
    "pendingPayments": 1,
    "totalSpent": 625.5,
    "feedbackCount": 2
  },
  "recentBookings": [
    {
      "bookingId": "BOOK12345",
      "receiverName": "John Doe",
      "receiverAddress": "123 Main Street, City, State",
      "parcelStatus": "IN_TRANSIT",
      "serviceCost": 125.5,
      "pickupTime": "07/08/2025 10:00",
      "dropoffTime": "07/08/2025 18:00",
      "hasPayment": true,
      "canProvideFeedback": false
    }
  ],
  "quickActions": [
    {
      "actionName": "New Booking",
      "actionDescription": "Book a new parcel",
      "actionUrl": "/booking",
      "iconClass": "fas fa-plus",
      "enabled": true
    },
    {
      "actionName": "Track Parcel",
      "actionDescription": "Track your parcel status",
      "actionUrl": "/tracking",
      "iconClass": "fas fa-search",
      "enabled": true
    },
    {
      "actionName": "My Bookings",
      "actionDescription": "View all your bookings",
      "actionUrl": "/my-bookings",
      "iconClass": "fas fa-list",
      "enabled": true
    },
    {
      "actionName": "Payment",
      "actionDescription": "Make payment for bookings",
      "actionUrl": "/payment",
      "iconClass": "fas fa-credit-card",
      "enabled": true
    },
    {
      "actionName": "Feedback",
      "actionDescription": "Provide feedback for delivered parcels",
      "actionUrl": "/feedback",
      "iconClass": "fas fa-star",
      "enabled": true
    },
    {
      "actionName": "Support",
      "actionDescription": "Contact customer support",
      "actionUrl": "/support",
      "iconClass": "fas fa-headset",
      "enabled": true
    }
  ]
}
```

### 2. Officer Dashboard

**Endpoint**: `GET /api/dashboard/officer`

**Authentication**: Required (JWT Token with OFFICER role)

**Description**: Returns comprehensive officer dashboard data

**Request**:

```
GET /api/dashboard/officer
Authorization: Bearer <your-jwt-token>
```

**Response**:

```json
{
  "welcomeMessage": "Welcome, Officer Smith!",
  "officerName": "Officer Smith",
  "officerEmail": "officer@parcel.com",
  "officerId": "OFF001",
  "stats": {
    "totalCustomers": 25,
    "totalBookings": 150,
    "activeBookings": 45,
    "pendingPickups": 12,
    "inTransitBookings": 18,
    "deliveredBookings": 95,
    "cancelledBookings": 10,
    "totalRevenue": 18750.0,
    "totalFeedback": 85,
    "averageRating": 4.2
  },
  "recentActivities": [
    {
      "activityType": "BOOKING",
      "description": "New booking created by Rahul Pase",
      "bookingId": "BOOK12345",
      "customerName": "Rahul Pase",
      "timestamp": "07/08/2025 14:30",
      "status": "NEW"
    }
  ],
  "managementActions": [
    {
      "actionName": "View All Bookings",
      "actionDescription": "Manage all parcel bookings",
      "actionUrl": "/officer/bookings",
      "iconClass": "fas fa-list",
      "enabled": true,
      "count": 150
    },
    {
      "actionName": "Track Parcels",
      "actionDescription": "Track parcel status",
      "actionUrl": "/officer/tracking",
      "iconClass": "fas fa-search",
      "enabled": true,
      "count": 0
    },
    {
      "actionName": "Delivery Status",
      "actionDescription": "Update delivery status",
      "actionUrl": "/officer/delivery-status",
      "iconClass": "fas fa-truck",
      "enabled": true,
      "count": 45
    },
    {
      "actionName": "Pickup Scheduling",
      "actionDescription": "Schedule parcel pickups",
      "actionUrl": "/officer/pickup-scheduling",
      "iconClass": "fas fa-calendar",
      "enabled": true,
      "count": 12
    },
    {
      "actionName": "Customer Management",
      "actionDescription": "Manage customer information",
      "actionUrl": "/officer/customers",
      "iconClass": "fas fa-users",
      "enabled": true,
      "count": 25
    },
    {
      "actionName": "Feedback Review",
      "actionDescription": "Review customer feedback",
      "actionUrl": "/officer/feedback",
      "iconClass": "fas fa-star",
      "enabled": true,
      "count": 85
    }
  ],
  "quickOverview": {
    "todayBookings": 8,
    "todayDeliveries": 5,
    "todayPickups": 3,
    "todayRevenue": 1250.0,
    "pendingActions": 12,
    "urgentBookings": 18
  }
}
```

### 3. Home Dashboard (Role-based)

**Endpoint**: `GET /api/dashboard/home`

**Authentication**: Required (JWT Token)

**Description**: Returns appropriate dashboard based on user role

**Request**:

```
GET /api/dashboard/home
Authorization: Bearer <your-jwt-token>
```

**Response**: Same as customer or officer dashboard based on user role

## Data Fields

### Customer Dashboard Fields

| Field                     | Description                  | Example                     |
| ------------------------- | ---------------------------- | --------------------------- |
| `welcomeMessage`          | Personalized welcome message | "Welcome back, Rahul Pase!" |
| `customerName`            | Customer's full name         | "Rahul Pase"                |
| `customerEmail`           | Customer's email address     | "rahulpase68@gmail.com"     |
| `customerId`              | Unique customer identifier   | "CUST001"                   |
| `stats.totalBookings`     | Total number of bookings     | 5                           |
| `stats.activeBookings`    | Currently active bookings    | 2                           |
| `stats.completedBookings` | Delivered bookings           | 3                           |
| `stats.pendingPayments`   | Bookings awaiting payment    | 1                           |
| `stats.totalSpent`        | Total amount spent           | 625.50                      |
| `stats.feedbackCount`     | Number of feedback provided  | 2                           |
| `recentBookings`          | List of recent bookings      | Array of booking objects    |
| `quickActions`            | Available action buttons     | Array of action objects     |

### Officer Dashboard Fields

| Field                     | Description                  | Example                   |
| ------------------------- | ---------------------------- | ------------------------- |
| `welcomeMessage`          | Personalized welcome message | "Welcome, Officer Smith!" |
| `officerName`             | Officer's full name          | "Officer Smith"           |
| `officerEmail`            | Officer's email address      | "officer@parcel.com"      |
| `officerId`               | Unique officer identifier    | "OFF001"                  |
| `stats.totalCustomers`    | Total registered customers   | 25                        |
| `stats.totalBookings`     | Total system bookings        | 150                       |
| `stats.activeBookings`    | Currently active bookings    | 45                        |
| `stats.pendingPickups`    | Bookings awaiting pickup     | 12                        |
| `stats.inTransitBookings` | Parcels in transit           | 18                        |
| `stats.deliveredBookings` | Successfully delivered       | 95                        |
| `stats.cancelledBookings` | Cancelled bookings           | 10                        |
| `stats.totalRevenue`      | Total system revenue         | 18750.00                  |
| `stats.totalFeedback`     | Total feedback received      | 85                        |
| `stats.averageRating`     | Average customer rating      | 4.2                       |
| `recentActivities`        | Recent system activities     | Array of activity objects |
| `managementActions`       | Available management actions | Array of action objects   |
| `quickOverview`           | Today's quick statistics     | Object with today's stats |

### Recent Booking Fields

| Field                | Description                      | Example                        |
| -------------------- | -------------------------------- | ------------------------------ |
| `bookingId`          | Unique booking identifier        | "BOOK12345"                    |
| `receiverName`       | Parcel receiver name             | "John Doe"                     |
| `receiverAddress`    | Delivery address                 | "123 Main Street, City, State" |
| `parcelStatus`       | Current parcel status            | "IN_TRANSIT"                   |
| `serviceCost`        | Booking cost                     | 125.50                         |
| `pickupTime`         | Scheduled pickup time            | "07/08/2025 10:00"             |
| `dropoffTime`        | Scheduled drop-off time          | "07/08/2025 18:00"             |
| `hasPayment`         | Whether payment is made          | true                           |
| `canProvideFeedback` | Whether feedback can be provided | false                          |

### Quick Action Fields

| Field               | Description                 | Example             |
| ------------------- | --------------------------- | ------------------- |
| `actionName`        | Action button name          | "New Booking"       |
| `actionDescription` | Action description          | "Book a new parcel" |
| `actionUrl`         | Navigation URL              | "/booking"          |
| `iconClass`         | FontAwesome icon class      | "fas fa-plus"       |
| `enabled`           | Whether action is available | true                |

### Management Action Fields

| Field               | Description                 | Example                      |
| ------------------- | --------------------------- | ---------------------------- |
| `actionName`        | Management action name      | "View All Bookings"          |
| `actionDescription` | Action description          | "Manage all parcel bookings" |
| `actionUrl`         | Navigation URL              | "/officer/bookings"          |
| `iconClass`         | FontAwesome icon class      | "fas fa-list"                |
| `enabled`           | Whether action is available | true                         |
| `count`             | Number of items to manage   | 150                          |

### Quick Overview Fields

| Field             | Description          | Example |
| ----------------- | -------------------- | ------- |
| `todayBookings`   | Today's new bookings | 8       |
| `todayDeliveries` | Today's deliveries   | 5       |
| `todayPickups`    | Today's pickups      | 3       |
| `todayRevenue`    | Today's revenue      | 1250.00 |
| `pendingActions`  | Pending actions      | 12      |
| `urgentBookings`  | Urgent bookings      | 18      |

## Menu Navigation Structure

### Customer Menu Options

1. **Home** - Navigate to customer dashboard
2. **Booking Service** - Create new parcel booking
3. **Tracking** - Track parcel status
4. **Previous Booking** - View booking history
5. **Contact Support** - Access support page
6. **Logout** - Clear session and redirect to login

### Officer Menu Options

1. **Home** - Navigate to officer dashboard
2. **Tracking** - Track any parcel status
3. **Delivery Status** - Update delivery status
4. **Pickup Scheduling** - Schedule parcel pickups
5. **View All Bookings** - Manage all bookings
6. **Logout** - Clear session and redirect to login

## Implementation Details

### Dashboard Data Calculation

1. **Customer Statistics**: Calculated from customer's own bookings
2. **System Statistics**: Calculated from all bookings in the system
3. **Recent Activities**: Latest booking activities sorted by timestamp
4. **Quick Actions**: Role-based action buttons with navigation URLs
5. **Real-time Data**: All statistics are calculated in real-time

### Security Features

1. **Role-based Access**: Customers can only access customer dashboard
2. **Officer Access**: Officers can access comprehensive system data
3. **JWT Authentication**: All endpoints require valid authentication
4. **Data Privacy**: Customers only see their own booking data

### Performance Optimization

1. **Efficient Queries**: Optimized database queries for statistics
2. **Limited Results**: Recent activities limited to prevent overload
3. **Caching Ready**: Structure supports future caching implementation

## Usage Examples

### Frontend Dashboard Integration

```javascript
// Load customer dashboard
async function loadCustomerDashboard() {
  try {
    const response = await fetch("/api/dashboard/customer", {
      headers: {
        Authorization: `Bearer ${getCustomerJWTToken()}`,
      },
    });

    const dashboard = await response.json();
    displayCustomerDashboard(dashboard);
  } catch (error) {
    console.error("Failed to load customer dashboard:", error);
  }
}

// Load officer dashboard
async function loadOfficerDashboard() {
  try {
    const response = await fetch("/api/dashboard/officer", {
      headers: {
        Authorization: `Bearer ${getOfficerJWTToken()}`,
      },
    });

    const dashboard = await response.json();
    displayOfficerDashboard(dashboard);
  } catch (error) {
    console.error("Failed to load officer dashboard:", error);
  }
}

// Display customer dashboard
function displayCustomerDashboard(dashboard) {
  const dashboardHtml = `
        <div class="customer-dashboard">
            <div class="welcome-section">
                <h1>${dashboard.welcomeMessage}</h1>
                <p>Customer ID: ${dashboard.customerId}</p>
            </div>
            
            <div class="stats-section">
                <div class="stat-card">
                    <h3>Total Bookings</h3>
                    <p class="stat-number">${dashboard.stats.totalBookings}</p>
                </div>
                <div class="stat-card">
                    <h3>Active Bookings</h3>
                    <p class="stat-number">${dashboard.stats.activeBookings}</p>
                </div>
                <div class="stat-card">
                    <h3>Total Spent</h3>
                    <p class="stat-number">₹${dashboard.stats.totalSpent}</p>
                </div>
            </div>
            
            <div class="recent-bookings">
                <h2>Recent Bookings</h2>
                ${dashboard.recentBookings
                  .map(
                    (booking) => `
                    <div class="booking-card">
                        <h4>${booking.bookingId}</h4>
                        <p><strong>Receiver:</strong> ${
                          booking.receiverName
                        }</p>
                        <p><strong>Status:</strong> ${booking.parcelStatus}</p>
                        <p><strong>Cost:</strong> ₹${booking.serviceCost}</p>
                        <div class="booking-actions">
                            ${
                              booking.hasPayment
                                ? '<span class="badge paid">Paid</span>'
                                : '<span class="badge unpaid">Unpaid</span>'
                            }
                            ${
                              booking.canProvideFeedback
                                ? "<button onclick=\"provideFeedback('" +
                                  booking.bookingId +
                                  "')\">Feedback</button>"
                                : ""
                            }
                        </div>
                    </div>
                `
                  )
                  .join("")}
            </div>
            
            <div class="quick-actions">
                <h2>Quick Actions</h2>
                <div class="action-grid">
                    ${dashboard.quickActions
                      .map(
                        (action) => `
                        <div class="action-card ${
                          action.enabled ? "enabled" : "disabled"
                        }" 
                             onclick="${
                               action.enabled
                                 ? "navigateTo('" + action.actionUrl + "')"
                                 : ""
                             }">
                            <i class="${action.iconClass}"></i>
                            <h4>${action.actionName}</h4>
                            <p>${action.actionDescription}</p>
                        </div>
                    `
                      )
                      .join("")}
                </div>
            </div>
        </div>
    `;

  document.getElementById("dashboard-container").innerHTML = dashboardHtml;
}

// Display officer dashboard
function displayOfficerDashboard(dashboard) {
  const dashboardHtml = `
        <div class="officer-dashboard">
            <div class="welcome-section">
                <h1>${dashboard.welcomeMessage}</h1>
                <p>Officer ID: ${dashboard.officerId}</p>
            </div>
            
            <div class="system-stats">
                <div class="stat-card">
                    <h3>Total Customers</h3>
                    <p class="stat-number">${dashboard.stats.totalCustomers}</p>
                </div>
                <div class="stat-card">
                    <h3>Total Bookings</h3>
                    <p class="stat-number">${dashboard.stats.totalBookings}</p>
                </div>
                <div class="stat-card">
                    <h3>Active Bookings</h3>
                    <p class="stat-number">${dashboard.stats.activeBookings}</p>
                </div>
                <div class="stat-card">
                    <h3>Total Revenue</h3>
                    <p class="stat-number">₹${dashboard.stats.totalRevenue}</p>
                </div>
                <div class="stat-card">
                    <h3>Average Rating</h3>
                    <p class="stat-number">${
                      dashboard.stats.averageRating
                    } ⭐</p>
                </div>
            </div>
            
            <div class="quick-overview">
                <h2>Today's Overview</h2>
                <div class="overview-grid">
                    <div class="overview-card">
                        <h4>New Bookings</h4>
                        <p>${dashboard.quickOverview.todayBookings}</p>
                    </div>
                    <div class="overview-card">
                        <h4>Deliveries</h4>
                        <p>${dashboard.quickOverview.todayDeliveries}</p>
                    </div>
                    <div class="overview-card">
                        <h4>Pickups</h4>
                        <p>${dashboard.quickOverview.todayPickups}</p>
                    </div>
                    <div class="overview-card">
                        <h4>Revenue</h4>
                        <p>₹${dashboard.quickOverview.todayRevenue}</p>
                    </div>
                </div>
            </div>
            
            <div class="management-actions">
                <h2>Management Actions</h2>
                <div class="action-grid">
                    ${dashboard.managementActions
                      .map(
                        (action) => `
                        <div class="action-card ${
                          action.enabled ? "enabled" : "disabled"
                        }" 
                             onclick="${
                               action.enabled
                                 ? "navigateTo('" + action.actionUrl + "')"
                                 : ""
                             }">
                            <i class="${action.iconClass}"></i>
                            <h4>${action.actionName}</h4>
                            <p>${action.actionDescription}</p>
                            <span class="count-badge">${action.count}</span>
                        </div>
                    `
                      )
                      .join("")}
                </div>
            </div>
            
            <div class="recent-activities">
                <h2>Recent Activities</h2>
                ${dashboard.recentActivities
                  .map(
                    (activity) => `
                    <div class="activity-card">
                        <div class="activity-icon">
                            <i class="fas fa-${getActivityIcon(
                              activity.activityType
                            )}"></i>
                        </div>
                        <div class="activity-details">
                            <h4>${activity.description}</h4>
                            <p><strong>Booking:</strong> ${
                              activity.bookingId
                            }</p>
                            <p><strong>Customer:</strong> ${
                              activity.customerName
                            }</p>
                            <p><strong>Time:</strong> ${activity.timestamp}</p>
                            <span class="status-badge ${activity.status.toLowerCase()}">${
                      activity.status
                    }</span>
                        </div>
                    </div>
                `
                  )
                  .join("")}
            </div>
        </div>
    `;

  document.getElementById("dashboard-container").innerHTML = dashboardHtml;
}

function getActivityIcon(activityType) {
  const icons = {
    BOOKING: "plus",
    PAYMENT: "credit-card",
    DELIVERY: "truck",
    PICKUP: "calendar",
    CANCELLATION: "times",
  };
  return icons[activityType] || "info";
}

function navigateTo(url) {
  // Handle navigation to different sections
  window.location.href = url;
}
```

## Best Practices

1. **Responsive Design**: Ensure dashboard works on all device sizes
2. **Real-time Updates**: Consider implementing WebSocket for live updates
3. **Loading States**: Show loading indicators while fetching dashboard data
4. **Error Handling**: Graceful error handling for failed API calls
5. **Accessibility**: Ensure dashboard is accessible to all users
6. **Performance**: Optimize dashboard loading time
7. **User Experience**: Provide clear navigation and intuitive interface

## Future Enhancements

1. **Real-time Notifications**: Live notifications for new bookings/activities
2. **Dashboard Customization**: Allow users to customize their dashboard
3. **Advanced Analytics**: Detailed charts and graphs for data visualization
4. **Export Functionality**: Export dashboard data to PDF/Excel
5. **Mobile App**: Native mobile app with dashboard functionality
6. **Multi-language Support**: Support for multiple languages
7. **Dark Mode**: Dark theme option for dashboard
8. **Widget System**: Customizable dashboard widgets
9. **Integration**: Integration with external systems and APIs
10. **AI Insights**: AI-powered insights and recommendations
