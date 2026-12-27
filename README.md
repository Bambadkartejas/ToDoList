# To-Do List App (Java)

A clean, zero-dependency **Java Swing desktop To-Do List application** inspired by [`naemazam/Advance-To-Do-App`](https://github.com/naemazam/Advance-To-Do-App).

> The reference repository is an Android Studio (Java) app. This implementation brings its design palette (`#FFFFFF` + `#4885ED`), workflow, and features to a standalone desktop Java application that compiles and runs directly on JDK 24 with no external dependencies or Android SDK required.

## Features

- **Add, Edit & Delete Tasks** — Clean modal form with title, description, clickable date picker, analog clock time picker, and optional event tag.
- **Interactive Date & Time Pickers** — Material-style calendar date dialog and draggable analog clock dial (`AM`/`PM`, hour & minute modes).
- **Task Alarms & 10-Minute Reminders** — Background scheduler checks due tasks, plays a gentle synthesized two-tone chime, and pops up an animated bell reminder dialog with **Snooze 10 min** and **Close** actions.
- **Completion Celebration** — Marking a task complete displays the congratulatory badge dialog while preserving the task under the **Completed** filter (with option to reopen or delete).
- **Calendar Overview** — Monthly grid highlighting dates containing tasks with blue dots (green when all tasks on that day are completed); click any date to inspect and edit its tasks.
- **Search & Filter Chips** — Quickly filter by `All`, `Upcoming`, or `Completed` and search across titles, descriptions, and events.
- **Persistent Local Storage** — Atomic JSON file persistence at `data/tasks.json` (zero external libraries).
- **Keyboard Shortcuts** — `Ctrl+N` (Add Task), `Ctrl+F` (Search), `Ctrl+K` (Calendar View), `Esc` (Close Dialog).

## Project Structure

```text
src/
├── main/java/com/todolist/
│   ├── Main.java                       # Application entry point
│   ├── model/Task.java                 # Task domain model
│   ├── storage/
│   │   ├── TaskRepository.java         # Persistence interface
│   │   └── JsonTaskRepository.java     # Zero-dependency atomic JSON repository
│   ├── service/
│   │   ├── TaskService.java            # Validation, CRUD, filtering, grouping
│   │   └── AlarmScheduler.java         # 10-min reminder & exact-time alarm service
│   └── ui/
│       ├── Theme.java                  # Colors, typography, rendering hints
│       ├── MainFrame.java              # Main window & shortcuts
│       ├── components/                 # RoundedButton, RoundedPanel, TaskCardPanel, EmptyStatePanel
│       └── dialogs/                    # DatePicker, TimePicker, TaskForm, Calendar, Alarm, Completed
└── test/java/com/todolist/
    └── TaskServiceTest.java            # Standalone unit & persistence test suite
build.bat                               # Compile with javac
run.bat                                 # Build (if needed) and launch the app
```

## Build & Run

Requires **Java 17+** (tested with **JDK 24**).

### Windows (Quick Start)
```bat
build.bat
run.bat
```

### Manual CLI
```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem -Recurse src\main\java -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d out $files
java -cp out com.todolist.Main
```

## Run Tests
```powershell
javac -encoding UTF-8 -cp out -d out src\test\java\com\todolist\TaskServiceTest.java
java -cp out com.todolist.TaskServiceTest
```
