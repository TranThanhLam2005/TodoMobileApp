x`[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/zqVInknP)
# To-Do App – Preliminary Assignment Submission
⚠️ Please complete **all sections marked with the ✍️ icon** — these are required for your submission.

👀 Please Check ASSIGNMENT.md file in this repository for assignment requirements.

## 🚀 Project Setup & Usage
**How to install and run your project:**  
✍️  
- Git clone <https://github.com/NAVER-Vietnam-AI-Hackathon/mobile-track-naver-vietnam-ai-hackathon-TranThanhLam2005>
- Open the project in Android Studio (or your preferred IDE).
- Sync Gradle dependencies.
- Run the app on an emulator or physical device.


## 🔗 Deployed Web URL or APK file
✍️ https://drive.google.com/file/d/1tG2DCp-7mnxVC3xjFsWnAJAw1buoEXSn/view?usp=drive_link


## 🎥 Demo Video
**Demo video link (≤ 2 minutes):**  
📌 **Video Upload Guideline:** when uploading your demo video to YouTube, please set the visibility to **Unlisted**.  
- “Unlisted” videos can only be viewed by users who have the link.  
- The video will not appear in search results or on your channel.  
- Share the link in your README so mentors can access it.  

✍️ [Paste your video link here]
https://youtu.be/VLHO1oWse0U

## 💻 Project Introduction

### a. Overview

✍️ This project is a To-Do App that helps users organize daily tasks, mark them as complete, and manage routines efficiently. It supports both permanent tasks (repeat every day) and specific daily tasks.

### b. Key Features & Function Manual

✍️ 
➕ Add new tasks (either permanent or daily).

✏️ Edit task name or details.

✅ Mark tasks as completed/uncompleted.

🗑️ Delete tasks.

📅 View tasks by specific date (daily overview).

🔄 Auto-sync tasks with Firebase backend.

### c. Unique Features (What’s special about this app?) 

✍️ 
Separation between repeating tasks and date-specific tasks.

Task completion tracked per day with subcollection in Firestore.

Past and future dates supported (Yesterday, Today, Tomorrow, or custom date).

Colorful UI with calendar navigation (weekly preview).

### d. Technology Stack and Implementation Methods

✍️ 
Frontend: Android (Kotlin, Jetpack Compose)

Backend: Firebase Firestore (real-time sync)

Auth: Firebase Authentication (Google/Email login)

Architecture: MVVM (ViewModel + UseCases + Repository pattern)

Dependency Injection: Hilt

### e. Service Architecture & Database structure (when used)

✍️
users/{userId}
└── sessions/{sessionId}
    └── tasks/{taskId}
        └── completions/{date} → { isDone: true/false }

└── dailyTasks/{date}
    └── tasks/{taskId}

- Sessions/Tasks: Permanent tasks
- DailyTasks: One-off tasks for a specific day
- Completions: Track task status per day

## 🧠 Reflection

### a. If you had more time, what would you expand?

✍️ 
- Add notifications/reminders for upcoming tasks.
- Support task categories or tags.
- Add weekly/monthly analytics dashboard to show productivity trends.
- Implement offline mode with local database sync.
- Pomodoro Timer with Foreground Service to help users stay focused during tasks and receive progress feedback in weekly/monthly summaries.


### b. If you integrate AI APIs more for your app, what would you do?

✍️
- Use AI to auto-generate daily plans from user’s habits.
- AI-powered task prioritization (what’s most important today).
- Natural language input: “Remind me to call mom every Sunday” → auto-task creation.


## ✅ Checklist
- [✅] Code runs without errors  
- [✅] All required features implemented (add/edit/delete/complete tasks)  
- [✅] All ✍️ sections are filled  
