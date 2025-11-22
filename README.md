
# FridgeBuddy

FridgeBuddy is a small Android application that helps users track items in their fridge, see what will expire soon, and request recipe suggestions based on current inventory. The project is implemented with Jetpack Compose, Room, Retrofit, Hilt, and Kotlin coroutines for CP3406 Assignment 2.

## 1. Features

### 1.1 Inventory management  
a) Add, view, search, and delete food items.  

b) Store quantity, category, storage location, and expiry date.

### 1.2 Recipe suggestions  
a) Query a remote API using the current inventory.  

b) Highlight used ingredients and missing ingredients for each recipe.

### 1.3 Basic statistics  
a) Count expired items and items close to expiry.  

b) Present a simple summary on the Stats screen.

### 1.4 User interface  
a) Single activity with a bottom navigation bar. 

b) Separate screens for Inventory, Recipes, Stats, and Settings.  

c) Consistent Material 3 design with clear empty and error states.

## 2. Architecture

### 2.1 UI layer  
a) Implemented with Jetpack Compose.  

b) Screens: `InventoryScreen`, `RecipesScreen`, `StatsScreen`, `SettingsScreen`.  

c) Shared components in `ui.components` such as `FridgeTopBar`, `ItemCard`, `LoadingState`, and `ErrorState`.

### 2.2 Domain layer  
a) Plain Kotlin data classes in `domain.model`.  

b) Examples: `FoodItem` and `Recipe`.  

c) Domain models are independent from Room entities and network DTOs.

### 2.3 Data layer  
a) Local data in `data.local` using Room with `FoodItemEntity`, `FoodItemDao`, and `FridgeBuddyDatabase`.  

b) Remote data in `data.remote` using Retrofit with `RecipeApiService` and `RecipeDto` models.  

c) `FoodRepository` in `data.repository` coordinates Room and Retrofit and exposes flows of domain models.

### 2.4 ViewModels and DI  
a) ViewModels live in `ui.screen.*` packages and expose immutable state flows.  

b) Hilt provides `FoodRepository`, Room database, DAO, Retrofit client, and WorkManager helpers.  

c) `FridgeBuddyApp` is annotated with `@HiltAndroidApp` to start dependency injection.

## 3. Technology Stack

### 3.1 Core technologies  
a) Kotlin with coroutines for asynchronous work.  

b) Jetpack Compose with Material 3 for UI.  

c) Room for local persistence of inventory items.  

d) Retrofit with Gson for Web API access to Spoonacular.  

e) Hilt for dependency injection and lifetime management.

f) WorkManager for background tasks related to expiry checks.

### 3.2 Testing libraries  
a) JUnit and `kotlinx-coroutines-test` for local unit tests. 

b) AndroidX Test, Espresso, and Compose UI Test for instrumented tests.

## 4. Project Structure

### 4.1 Main packages  
a) `data.local` - Room database and DAO definitions.  
b) `data.remote` - Retrofit service interface and recipe DTOs.  
c) `data.repository` - `FoodRepository` facade for the ViewModels.  
d) `domain.model` - Domain data classes used by the UI.  
e) `ui.components` - Reusable composable components.  
f) `ui.screen.inventory`, `.recipes`, `.stats`, `.settings` - Screen UIs and ViewModels.  
g) `ui.navigation` - Navigation graph and bottom navigation configuration.

### 4.2 Test packages  
a) `app/src/test/...` - Unit tests for DAO, repository, and ViewModel logic.  
b) `app/src/androidTest/...` - Instrumented navigation and inventory UI tests.

## 5. Setup and Installation

### 5.1 Prerequisites  
a) Android Studio Giraffe or newer.  
b) JDK 11 installed and configured.  
c) Android SDK with API level 36 for compile and target.  
d) Device or emulator running Android 7.0 (API 24) or higher.

### 5.2 Clone and open  
a) Clone the repository from GitHub to your local machine.  
b) Open the project folder in Android Studio.  
c) Let Gradle sync and download all dependencies.

### 5.3 API key configuration  
a) The Spoonacular API key is defined as a `buildConfigField` in `app/build.gradle.kts`.  
b) Replace the placeholder value with your own key if required.  
c) Rebuild the project after changing the key.

```kotlin
buildConfigField(
    "String",
    "SPOONACULAR_API_KEY",
    "\"<your_api_key_here>\""
)
```

## 6. Running the Application

### 6.1 Deploy steps

a) Connect a device with USB debugging enabled or start an emulator.

b) Select the `app` configuration in Android Studio.

c) Click **Run** to build and install the application.

### 6.2 Start experience

a) The Inventory tab opens first and shows the current items.

b) The Recipes tab suggests recipes based on inventory contents.

c) The Stats tab shows a simple expiry summary.

d) The Settings tab is reserved for preferences and future options.

## 7. Testing

### 7.1 Local unit tests

a) `FoodItemDaoTest` verifies ordering, upsert, deletion, and expired item queries using a fake DAO.

b) `FoodRepositoryTest` checks mapping between entities and domain models plus expired item logic.

c) `InventoryViewModelTest` asserts that `uiState` exposes repository data and empty states correctly.

Run:

```bash
./gradlew testDebugUnitTest
```

### 7.2 Instrumented UI tests

a) `NavigationUiTest` checks visibility of all bottom navigation destinations and their navigation.
b) `InventoryScreenTest` verifies the empty state and navigation from the add item action.

Run:

```bash
./gradlew connectedDebugAndroidTest
```

## 8. User Flow

### 8.1 Inventory screen

a) Use the search field to filter items by name.

b) Tap the plus floating action button to add a new item.

c) Tap an item card to view or edit details.

### 8.2 Recipes screen

a) Shows recipe suggestions that match the current inventory.

b) Marks which ingredients are available and which are missing.

### 8.3 Stats and Settings

a) Stats presents a summary focused on expiry information.

b) Settings provides a home for configuration and future user preferences.

## 9. Assumptions and Limitations

### 9.1 Data and connectivity

a) The Spoonacular API requires a valid key and internet access.

b) Network failures are surfaced as simple error states in the UI.

### 9.2 Behavioural limits

a) Expiry handling relies on device timestamps and uses the device time zone.

b) Statistics are intentionally simple and match the assignment scope.

c) WorkManager configuration is suitable for coursework and not tuned for production scale.

## 10. Future Enhancements

### 10.1 Planned improvements

a) Add notifications for items close to expiry.

b) Extend filtering and sorting options on the inventory screen.

c) Support multiple fridges or named locations.

### 10.2 Nice to have features

a) Detailed recipe views with step descriptions and images.

b) Settings for measurement units, dietary filters, and theme choices.

## 11. Acknowledgements

### 11.1 Course context

a) FridgeBuddy is developed for CP3406 Assignment 2 in mobile app development.

b) The project demonstrates modern Android practices such as Compose, Room, Retrofit, Hilt, and testing.

### 11.2 External services

a) The application uses open source Android libraries from Jetpack and related ecosystems.

b) Recipe data is retrieved from the Spoonacular API for educational purposes.
