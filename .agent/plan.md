# Project Plan

NutriVision: A nutritional scanner and information app. It enables users to scan food items using their device camera, search a nutritional database, log meals, track daily intake against personalized goals, and receive AI-powered nutritional advice via Gemini. Includes features like meal history, profile management with BMI calculation, and nutritional analytics. Built with Material Design 3.

## Project Brief

# NutriVision Project Brief

NutriVision is a smart nutritional companion designed to help users understand their dietary habits through AI-powered scanning and personalized tracking. The app provides instant nutritional insights and coaching to help users reach their health goals.

## Features

1.  **AI-Powered Food Scanner**: Utilize the device camera to identify food items and instantly retrieve detailed nutritional information (calories, macros, vitamins).
2.  **Nutritional Intake Tracking**: Log daily meals and monitor progress against personalized nutritional goals using an intuitive dashboard.
3.  **Gemini AI Nutritional Advice**: Integrated Gemini AI to analyze eating patterns and provide personalized dietary suggestions and meal improvements.
4.  **Health Profile & BMI Management**: Manage personal health metrics, calculate BMI, and maintain a comprehensive history of meal logs and nutritional analytics.

## High-Level Technical Stack

*   **Language**: Kotlin
*   **UI Framework**: Jetpack Compose (Material Design 3)
*   **Navigation**: Jetpack Navigation 3 (State-driven architecture)
*   **Adaptive Strategy**: Compose Material Adaptive Library (for seamless transitions between foldable, tablet, and mobile screens)
*   **Concurrency**: Kotlin Coroutines & Flow
*   **Networking**: Retrofit & OkHttp
*   **Camera API**: CameraX (for high-performance food scanning)
*   **AI Integration**: Google Generative AI SDK (Gemini)
*   **Local Persistence**: Room Database (for storing meal history and profile data)
*   **Image Loading**: Coil (Compose-first image loading)

## Implementation Steps

### Task_1_Infrastructure_Profile: Setup project infrastructure including Navigation 3, Room database for profile and meal logs, and implement the User Profile screen with BMI calculation.
- **Status:** COMPLETED
- **Updates:** Implemented Room database for Profile and Meals. Set up Navigation 3 with serializable routes. Created the User Profile screen with BMI calculation logic. Verified build success and UI functionality.
- **Acceptance Criteria:**
  - Navigation structure is implemented
  - Room database schemas for Profile and Meals are defined
  - User Profile screen allows entering data and calculates BMI correctly
  - Project builds successfully

### Task_2_AI_Food_Scanner: Integrate CameraX for food scanning and Google Generative AI SDK (Gemini) to identify food items and retrieve nutritional information.
- **Status:** COMPLETED
- **Updates:** Integrated CameraX for food scanning. Implemented GeminiService using the Generative AI SDK (gemini-1.5-flash) to analyze food images. Added secure API key handling via local.properties and BuildConfig. Created the Scanner UI with permissions handling and meal logging capability. Verified build success.
- **Acceptance Criteria:**
  - CameraX preview is functional
  - Gemini API key is integrated and secure
  - App identifies food items from camera/images
  - Nutritional data (calories, macros) is successfully fetched and displayed

### Task_3_Dashboard_Meal_Logging: Implement the main Dashboard UI to show daily nutritional progress and the Meal Logging system to save scanned or manual entries to Room.
- **Status:** COMPLETED
- **Updates:** Implemented the Dashboard UI with real-time calorie and macro progress tracking. Integrated Room database queries to fetch daily totals and calculate personalized goals based on user profile. Added a list view for today's meals with deletion support. Verified real-time UI updates and data persistence.
- **Acceptance Criteria:**
  - Dashboard displays daily calorie/macro intake vs goals
  - Meals can be logged and persisted in Room database
  - UI updates in real-time when a new meal is logged

### Task_4_AI_Advice_Analytics: Implement AI-powered nutritional advice using Gemini to analyze meal history and create the Nutritional Analytics/History screens.
- **Status:** COMPLETED
- **Updates:** Implemented AI-powered nutritional advice using Gemini to analyze meal history and provide personalized insights. Created the History screen to browse past logs and a custom Canvas-based Bar Chart for weekly nutritional analytics. Updated navigation to include these new features. Verified functional integration and UI consistency.
- **Acceptance Criteria:**
  - Gemini provides personalized dietary suggestions based on meal history
  - Meal history screen displays previous entries with details
  - Nutritional analytics (charts/trends) are visible and accurate

### Task_5_Polish_Verify: Refine UI with Material 3, implement Edge-to-Edge display, create an adaptive app icon, and perform final verification.
- **Status:** COMPLETED
- **Updates:** Fixed missing CAMERA permission in AndroidManifest.xml. Replaced raw JSON errors with user-friendly error messages and retry logic in the Scanner and AI Coach screens. Added defensive checks for missing API keys. Implemented imePadding in the Profile screen to handle the soft keyboard correctly. Verified build success.
- **Acceptance Criteria:**
  - App follows Material 3 guidelines and vibrant color scheme
  - Adaptive app icon is implemented
  - Full Edge-to-Edge display is functional
  - Application is stable (no crashes) and meets all project requirements
  - Build passes and all existing tests pass
- **Duration:** N/A

