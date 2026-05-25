# COMPASS - Complaint, Pathway, And Support Services

A comprehensive university campus facility management system built with JavaFX.

## Features

### 🗺 GUI & Web - Map Visualization & Complaint Forms
- Interactive campus map with dormitory markers
- Color-coded occupancy indicators (Green/Orange/Red)
- Search and filter by campus zone
- Complaint submission form with photo upload
- Web portal with Leaflet.js map integration

### 💾 Database - Dorm Inventory & Location Metadata
- SQLite database with dormitory inventory
- Room-level occupancy tracking
- GeoJSON location metadata for mapping
- Complaint history storage
- Full-text search indexes

### 🔄 Multi-threading - Background Status Sync & Search Optimization
- Scheduled background sync service (30-second intervals)
- Parallel stream search with caching
- Offline complaint queuing
- Non-blocking async operations

### 🌐 Network - Real-time Remote Reporting & Navigation
- REST API for complaint submission
- OSRM walking route navigation
- Geolocation-based directions
- HTTP client with timeout handling

### 📁 File Processing - Photo Uploads & Maintenance Reports
- Image upload with resize/compression
- CSV and HTML report generation
- Automatic photo cleanup (keeps last 5)
- File size validation (10MB limit)

## Tech Stack
- **Frontend:** JavaFX 21, FXML, CSS
- **Backend:** Spring Boot 3.2
- **Database:** SQLite
- **Web:** HTML5, CSS3, JavaScript, Leaflet.js
- **Build:** Maven

## Getting Started

### Prerequisites
- JDK 17+
- Maven 3.8+

### Build & Run
```bash
# Clone repository
git clone https://github.com/yourusername/compass.git
cd compass

# Build project
mvn clean package

# Run JavaFX application
mvn javafx:run

# Run Spring Boot server (for web features)
mvn spring-boot:run