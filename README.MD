# Product Browser (Kotlin Multiplatform)

A modern, cross-platform e-commerce browsing application built natively for Android and iOS using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**.

## 📱 Features

- **Product List:** Browse paginated lists of products with seamless scroll-to-load capabilities.
- **Category Filtering:** Dynamically fetch and filter products by popular categories.
- **Product Details:** View rich product specifications, including a swipeable image gallery, discount calculations, dynamically styled stock badges, and customer reviews.
- **Interactive Search:** Live search functionality featuring persistent local caching of recent search queries.
- **Rich UI:** Features beautiful Shimmer skeleton loading screens, graceful error handling, and a custom Material 3 color palette.

---

## 📋 Business Requirements Summary

The core objective of this project was to construct a responsive, dual-platform e-commerce storefront capable of handling real-world business logic and constraints. 
The requirements achieved include:
1. **API Integration:** Seamlessly fetching, parsing, and displaying remote JSON catalogs (All Products, Categories, Search queries).
2. **Business Logic:** 
   - Dynamically calculating original struck-through prices based on discount percentages.
   - Managing inventory states (Green "In Stock" vs. Orange "Low Stock" indicators).
   - Displaying accurate average star ratings.
3. **User Retention Features (Bonus):** Persisting recent search history locally so users can quickly return to prior queries.

---

## 🏗️ Architecture Overview

The app follows a modern **MVVM (Model-View-ViewModel)** architecture paired with the **Repository Pattern** to ensure a strict separation of concerns, testability, and highly reusable code across platforms.

### Tech Stack & Libraries
- **UI Framework:**  Compose Multiplatform
- **Networking:** Ktor Client (Multiplatform)
- **Dependency Injection:** Koin (Multiplatform)
- **Image Loading:** Coil 3 (Multiplatform)
- **Pagination:** Cash App Paging 3 (Multiplatform)
- **Local Storage:** Multiplatform Settings (for search history caching)
- **Asynchrony:** Kotlin Coroutines & Flow (`StateFlow` / `SharedFlow`)

### Module Structure
- `androidApp`: The Android specific entry point and native container.
- `iosApp`: The iOS specific Xcode project and native container.
- `sharedUI` (Common Module): 
  - **`models/`**: Kotlin Serializable data classes representing API JSON.
  - **`network/`**: The Ktor `ApiService` and the `NetworkResponse` sealed wrapper to gracefully catch HTTP and Socket exceptions.
  - **`db/`**: The `PerfManager` which manages local key-value storage.
  - **`ui/`**: Contains the Screens, ViewModels, and Repositories for the App. State is pushed to the UI via immutable `UiState` data wrappers.

---

## 🧪 Testing

The repository logic is backed by Kotlin Multiplatform Unit Tests located in the `sharedUI/src/commonTest` directory.
- Used **Ktor MockEngine** to mock HTTP responses and intercept 404/500 errors without hitting a real server.
- Used **MapSettings** (an in-memory setting implementation) to validate the search history caching limits and update sorting. 

---

## 🛠️ Assumptions & Trade-offs

1. **Pagination Placeholder Data:** Since standard Compose Paging placeholders can sometimes cause UI stuttering, a custom `ShimmerProductCard` was implemented specifically during the `LoadStateLoading` lifecycle to provide a smoother, more modern skeleton layout experience.
2. **Search History Limit:** It was assumed that infinitely storing search history is bad practice. The `SearchRepository` enforces a strict 10-item cap on recent searches, automatically popping the oldest search off the stack.
3. **Error Handling:** Rather than letting the app crash on malformed JSON or lost internet connections, a `NetworkResponse` wrapper was utilized. This trades slightly more boilerplate code in the Repository for highly stable, user-friendly UI Error views.
4. **Image Swiping:** Assumed that missing images in the API array should gracefully fallback to the product's primary `thumbnail` to prevent empty UI boxes in the Product Details screen.

---

## 🚀 How to Build and Run

### Prerequisites
- **Android Studio** (Koala or newer recommended)
- **Xcode** (15.0 or newer)
- **Kotlin Multiplatform Mobile (KMM) Plugin** installed in Android Studio.
- JDK 17

### Running on Android
1. Open the project in Android Studio.
2. Wait for Gradle to sync.
3. Select `androidApp` from the run configurations dropdown in the top toolbar.
4. Select an Android Emulator or connected physical device.
5. Click **Run** (Play button).

### Running on iOS
1. Open the project in Android Studio.
2. Select `iosApp` from the run configurations dropdown.
3. Select an iOS Simulator (e.g., iPhone 15 Pro).
4. Click **Run**.
*Alternatively, you can open the `/iosApp/iosApp.xcworkspace` directly in Xcode and click "Play".*

---
