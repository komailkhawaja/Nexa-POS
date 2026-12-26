<<<<<<< HEAD
# NexaPOS – Point of Sale Management System

NexaPOS is an Android-based Point of Sale (POS) management application designed to simplify daily shop operations. It provides an integrated platform for managing products, customers, sales, purchases, inventory, reports, staff access, and shop information.

## Technologies Used

- Java
- XML
- Android Studio
- Android SDK
- Google Maps SDK
- PHP
- JSON
- SharedPreferences

## Features

### Staff Login
- Secure login interface with username and password validation.
- Remember Me functionality.
- Clear login fields.
- Contact Owner option.
- Dashboard access after successful authentication.

### Dashboard
- Overview of shop operations.
- Sales and inventory summaries.
- Navigation to different management modules.
- Options menu for additional functionality.

### Product Management
- Manage product information.
- View product records.
- Context menu for product-related actions.
- Inventory tracking and low-stock information.

### Customer Management
- Manage customer records.
- View customer information.
- Context menu for customer-related actions.

### Sales Management
- Record and manage sales transactions.
- Track sales information.
- Update inventory after transactions.

### Purchase Management
- Manage purchase records.
- Track purchasing activities.
- Maintain inventory information.

### Reports and Analytics
- Sales reports.
- Purchase reports.
- Stock reports.
- Sorting functionality for report records.

### Settings
- Manage shop preferences.
- Save settings using Android SharedPreferences.

### Help and Support
- Dedicated help screen.
- Support information and contact options.
- Offline help information.

### Shop Location
- Interactive Google Maps integration.
- Display the main shop location.
- Show multiple branch locations using map markers.
- Retrieve branch information through a PHP backend.

## Backend Integration

The application uses a PHP backend to provide branch information.

Backend components include:
- `branches.php` – Provides shop branch information.
- `common.php` – Contains shared backend functionality.
- `data.json` – Stores application data.

## Project Structure

```text
NexaPOS/
├── app/
│   └── src/main/
│       ├── java/com/example/nexapos/
│       ├── res/
│       └── AndroidManifest.xml
├── nexapos/
│   ├── branches.php
│   ├── common.php
│   └── data.json
├── build.gradle.kts
└── README.md
```

## Setup and Installation

1. Clone or download the repository.
2. Open the project in Android Studio.
3. Allow Gradle synchronization to complete.
4. Configure the required Android SDK.
5. Configure a valid Google Maps API key with the necessary Maps SDK access.
6. Install XAMPP or another PHP server.
7. Place the `nexapos` backend folder inside the server's `htdocs` directory.
8. Start Apache.
9. Configure the backend URL in the Android application.
10. Run NexaPOS on an Android emulator or physical device.

### Backend URL

For Android Emulator:

```text
http://10.0.2.2/nexapos/
```

For a physical Android device, use your computer's local network IP address.

## Data Storage

- Shop preferences are stored using SharedPreferences.
- Branch information is retrieved through the PHP backend.
- Product, customer, sales, and purchase information is handled by the application.

## Project Information

**Project Name:** NexaPOS  
**Platform:** Android  
**Programming Language:** Java  
**User Interface:** XML  
**Backend:** PHP  
**Data Format:** JSON

NexaPOS is designed to provide a simple and organized solution for everyday point-of-sale and shop management operations.
=======

>>>>>>> 7d81061a22734a4f757ea3ce3046c84d7d8d1e43
