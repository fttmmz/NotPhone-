# NotPhone

## About the Project

NotPhone is a native Android application that combines productivity
with humor. It acts like a phone inside a phone, allowing users to
manage notes, tasks and events while interacting with a phone that
has its own personality.

The application includes Android and Nokia interfaces, different
moods, Chaos Mode and Safe Mode.

## Target Users

NotPhone is designed for students who want to organize their daily
activities, remember important events and manage their tasks in a
more interactive and entertaining way.

## Main Workflows

### 1. MEMORY to TIME
- Create a note about a birthday.
- Accept NotPhone's suggestion to create an event.
- Review the prefilled event details.
- Save the event and view it in the calendar.

### 2. MEMORY to CHOICE
- Create a note about an upcoming exam.
- Use the suggested task creation option.
- Review and save the task in CHOICE.
- Manage or complete the task.

### 3. TIME to CHOICE
- Create an upcoming event in TIME.
- Accept the suggestion to generate preparation tasks.
- View the generated tasks in CHOICE.
- Complete tasks normally or through photo proof.

## Additional Feature: Paradox Detector

The Paradox Detector checks whether an event overlaps with another
saved event. When a conflict is detected, NotPhone displays a warning
containing the conflicting event names. The user can change the
event time or choose to save it anyway.

Events that end exactly when another event begins are not treated
as overlapping.

## Other Features

- Android and Nokia interfaces
- User profile and mood system
- Chaos Mode and Safe Mode
- Notes, search and time capsules
- Task creation and postponement
- Calendar and event countdowns
- Task roulette
- Clock and alarm challenge
- Shake detection and riddles
- Photo proof for task completion
- Overdue task guilt dialog
- Achievements
- Logout while keeping saved data

## Technologies Used

- Java
- XML layouts
- Android Studio
- Room Database
- SharedPreferences
- Android Activities and Fragments
- Explicit and implicit intents
- Custom ListView adapters
- Android sensors and camera intents

## Data Persistence

Room Database stores notes, tasks and calendar events locally.
SharedPreferences stores application settings, user preferences
and achievements. Photo proof images are stored in internal storage.

## Build and Run

1. Clone the repository:

   git clone https://github.com/fttmmz/NotPhone-.git

2. During integration, check out the integration-test branch.
3. Open the project folder in Android Studio.
4. Allow Gradle synchronization to complete.
5. Install Android SDK 37 if required.
6. Select an Android emulator or physical device running API 26 or higher.
7. Press Run to launch NotPhone.
8. Complete the initial setup and select your preferred interface.

## Screenshots

### Home Screen
![Home Screen](screenshots/home.png)

### MEMORY and Notes
![Memory](screenshots/memory.png)

### TIME and Paradox Detector
![Time](screenshots/time.png)

### Nokia Interface
![Nokia](screenshots/nokia.png)

## Manual Testing

| ID | Test | Steps | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| T01 | Normal workflow | Create a birthday note, accept the event suggestion and save the event. | The event is created and displayed in TIME. | Event created and displayed successfully. | Pass |
| T02 | Invalid input | Open the event editor and attempt to save without a title. | A validation message appears and the event is not saved. | Validation message displayed. | Pass |
| T03 | Empty search result | Search MEMORY using text that does not match a saved note. | No matching notes are displayed. | The filtered list displayed no matching notes. Clearing the search restored the list. | Pass |
| T04 | Persistence | Create calendar events, stop the app and reopen it. | Previously saved events are recovered. | Saved events remained available after reopening. | Pass |
| T05 | Paradox Detector edge case | Create overlapping events, then change the second event to start exactly when the first ends. | A warning appears for overlapping events but not for adjacent events. | Overlap warning appeared and adjacent events were accepted without a warning. | Pass |

Additional checks included task roulette, event preparation tasks,
achievements, photo proof, normal task completion, the guilt dialog
preview and team credits.

## Team Contributions

### Fatima Zayed Othman
- System setup and user interface
- Android and Nokia interfaces
- Mood and chaos settings
- Home screen and navigation
- Notifications and system interactions

### Maitha Masood Alzarooni
- MEMORY and CHOICE modules
- Notes and task management
- Room Database and repository
- Note reactions and time capsules
- Task postponement and data persistence

### Fatma Ibrahim Khammas
- TIME module and calendar
- Event management and countdowns
- Paradox Detector
- Alarm, roulette and photo proof challenges
- Achievements and credits
- Integration, testing and documentation

## Credits

Developed by Fatima Zayed Othman, Maitha Masood Alzarooni
and Fatma Ibrahim Khammas as part of the Mobile Application
Development course at the University of Sharjah.

The project uses Android SDK, AndroidX, Material Components
and Room libraries.
