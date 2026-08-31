# Experiment 13: Firebase Realtime Chat Application

A real-time messaging chat program leveraging:
- **Firebase Authentication**: User authentication via email/password.
- **Firebase Realtime Database**: Stores message lists and syncs messages across client devices instantly.

## How to Set Up Firebase (Required to Run)
Since Firebase requires a unique configuration descriptor, you must register the project on the Firebase console:

### Step 1: Create a Project
1. Open the [Firebase Console](https://console.firebase.google.com/).
2. Click **Add project** and name it `MPC-Practical-Chat`.

### Step 2: Register Android App
1. Inside the project overview, click the Android icon to add an application.
2. Enter the exact package identifier: **`com.example.firebasechatapp`**.
3. Download the generated **`google-services.json`** file.
4. Drag and copy `google-services.json` inside your local directory at `13_FirebaseChatApp/app/` (adjacent to `build.gradle`).

### Step 3: Enable Authentication
1. On the left sidebar menu, click **Build -> Authentication**.
2. Click **Get Started**, choose the **Email/Password** provider, and toggle it to **Enabled**.

### Step 4: Setup Realtime Database
1. Go to **Build -> Realtime Database** and click **Create Database**.
2. Select database location, click Next, and start in **Test mode** (which allows read/write access for testing).
3. Click Enable.

### Step 5: Run the App
1. Open `13_FirebaseChatApp` in Android Studio and run it.
2. Create multiple accounts in the registration portal to test real-time chat between multiple devices!


## Learning Evaluation Tasks

To evaluate your understanding of Firebase Authentication and Database listeners:
1. **Multi-Channel Chat Rooms**: Add a spinner selection box to let users choose between chat channels (e.g., "General Chat" vs "MPC Lab Study"). Update your Database Reference dynamically to read/write from `/messages/general` or `/messages/mpc`.
2. **Real-time Message Deletion**: Implement long-click detection on chat bubbles. If the message belongs to the current user, show a dialog allowing them to delete the message from the Firebase database.
