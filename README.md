# Book your ride - Android Application

"Book your ride" is a modern Android application designed to provide a seamless ride-booking experience. Users can select pickup and destination points on an interactive map, view real-time Air Quality Index (AQI) information for their locations, and manage their booking history.

## Key Features

- **Interactive Map Selection**: Select pickup (A) and destination (B) points directly on a Google Map.
- **AQI Integration**: Automatically fetches and displays the Air Quality Index for selected locations.
- **Location Nicknames**: Personalize your frequently used locations by assigning custom nicknames.
- **Ride Booking**: Simulated ride booking flow with mock API responses and price calculation.
- **Booking History**: View a persistent list of all past bookings, including location names and prices.
- **Reactive Architecture**: Built using a strictly unidirectional data flow with Room database as the single source of truth.

## Tech Stack

- **UI**: 100% Jetpack Compose for a modern, declarative user interface.
- **Architecture**: MVVM (Model-View-ViewModel) with a focus on reactive programming using Kotlin Flows.
- **Dependency Injection**: Hilt for robust and testable dependency management.
- **Local Persistence**: Room Database for caching locations and storing booking history.
- **Networking**: Retrofit and OkHttp for API communication, with a Mock Interceptor for development.
- **Maps**: Google Maps Compose library for seamless map integration.
- **Asynchronous Logic**: Kotlin Coroutines for efficient background processing.

## Getting Started

### Prerequisites

- Android Studio Ladybug or newer.
- JDK 17 or higher.
- A Google Maps API Key (with Maps SDK for Android enabled).
- An AQICN API Token (for Air Quality data).

### Configuration

The project uses the **Secrets Gradle Plugin** to keep API keys secure and out of version control.

1.  Find file named `local.properties` in the root directory.
2.  Add your actual API keys to the `local.properties` file:
    ```properties
    MAPS_API_KEY=your_google_maps_api_key_here
    AQI_API_KEY=your_aqicn_api_token_here
    ```

### Build and Run

1.  Open the project in Android Studio.
2.  Allow the project to perform a **Gradle Sync**.
3.  Select the `app` module and click **Run** to deploy the application to your emulator or physical device.

## Project Structure

- `data`: Contains the repository layer, local database (Room), and remote API definitions (Retrofit).
- `di`: Hilt modules for providing dependencies.
- `navigation`: Jetpack Navigation graph and event definitions.
- `ui`: Jetpack Compose screens, ViewModels, and UI-specific data models organized by feature.
- `ui/theme`: Application theme, typography, and color definitions.

---
Created by Deepanshu Namdeo
