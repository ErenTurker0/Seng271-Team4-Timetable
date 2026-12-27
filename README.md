# Department Course Timetable Management System

A stand-alone, console-based Java application developed for **Çankaya University — SENG 271 (Team 04)**. The system loads department course, instructor, room, and constraint data from external files, automatically generates conflict-free weekly timetables, supports validated manual edits, reports unscheduled sessions, and exports classroom request email drafts and timetable summaries.

## Team
| Name | GitHub |
| --- | --- |
| Efe Can | [@efe-can-dev](https://github.com/efe-can-dev) |
| Eren Türker | [@ErenTurker0](https://github.com/ErenTurker0) |

## Requirements
- **Java:** JDK 21 (LTS) or later *(tested on Java 21.0.12.1 LTS)*
- **External libraries:** None (Standard Java SE libraries only)

## How to Compile and Run

### Using Terminal
Run the following commands from the repository root directory:

    javac -d out src/*.java
    java -cp out Main

### Using IntelliJ IDEA
1. Open the project folder in IntelliJ IDEA.
2. Ensure `src` is marked as **Sources Root** and the Run Configuration working directory is set to the repository root (so the application can read the `data/` folder).
3. Run `Main.java`.

## Input Files
All input files are stored in the `data/` directory (detailed formats and validation rules are documented in Section 5 of the SRS):

| File | Format | Content |
| --- | --- | --- |
| `data/courses.csv` | CSV | Course code, title, year group (1–4), instructor ID, theory/lab hours, student count, room type |
| `data/instructors.txt` | TXT | Instructor ID, name, and unavailable days/time slots |
| `data/rooms.csv` | CSV | Room ID, seating capacity, and type (`Classroom` / `Standard` or `Laboratory`) |
| `data/constraints.txt` | TXT | Special requests (`Fixed time`, `Specific room`, `Instructor unavailable day`, `Laboratory before theory`, `Room unavailable`, `Preferred time`) |

## Using the Application
| Menu Option | Description |
| --- | --- |
| `1` | Load and validate input files from `data/` (skips invalid records/references with warnings without terminating) |
| `2` | Generate weekly timetable automatically (Step 1/2: mandatory fixed-time requests; Step 2/2: remaining sessions using two-pass hard/soft constraint evaluation) |
| `3` | View weekly timetable grid and session details by year group (Years `1`–`4`, or `0` for all years) |
| `4` | View all scheduled sessions sorted by day, time, and year group |
| `5` | View unscheduled sessions (`NO ROOM` / `CONSTRAINT` reasons) and soft-constraint warnings |
| `6` | Manually modify/move or remove an assignment (rejects hard-constraint violations; asks `y/n` confirmation on soft-constraint warnings) |
| `7` | Generate formal classroom request email drafts for unscheduled sessions and save to `docs/final/classroom_requests.txt` |
| `8` | Save scheduled and unscheduled session summary to `docs/final/timetable_output.txt` |
| `0` | Exit the application |

## Outputs
Generated files are saved under `docs/final/`:
- `docs/final/timetable_output.txt` — Exported summary of all scheduled sessions and unscheduled sessions with failure reasons (Option 8).
- `docs/final/classroom_requests.txt` — Formal classroom request email drafts for unscheduled sessions (Option 7).

## Repository Structure

    data/                Input files (courses.csv, instructors.txt, rooms.csv, constraints.txt)
    src/                 Java 21 source code (Main, DataManager, Scheduler, ReportGenerator, ClassroomRequestExporter, domain classes)
    docs/requirements/   Software Requirements Specification (SRS)
    docs/design/         Software Design Document (SDD) and UML/flowchart diagram files
    docs/testing/        Manual test results (Test-Results-Final.pdf)
    docs/checkpoints/    Checkpoint reports
    docs/final/          Generated sample outputs (timetable_output.txt, classroom_requests.txt)

## Versions
| Version | Status / Date | Summary |
| --- | --- | --- |
| Code v1 | 08.11.2026 | Project skeleton, domain classes, and initial console menu |
| Code v2 – v4 | Completed | Input parsing/validation (`DataManager`), core scheduling, and conflict detection (Checkpoint 2) |
| Code v5 | Completed | Full hard/soft constraint engine (`HC-01`–`HC-09`, `SC-01`–`SC-04`), special requests, and manual editing |
| Code v6 / Final | 22.12.2026 (`7bbcecf`) | Classroom request email export (`ClassroomRequestExporter`), file export (`docs/final/`), final testing (14/14 Pass), and documentation |

## Known Limitations
- **Greedy two-pass heuristic:** The scheduler places fixed-time sessions first, then remaining sessions (theory before lab, largest classes first) using a two-pass approach (Pass 1 avoids soft-constraint violations; Pass 2 relaxes soft constraints while strictly enforcing `HC-01`–`HC-09`). It does not use global backtracking or ILP/SAT optimization.
- **Unscheduled sessions on resource shortages:** When no suitable room or conflict-free slot exists, the session is intentionally left unscheduled and reported under Option 5 (e.g., in the sample dataset, `SENG101-L` with 70 students and `SENG201-L` with 55 students exceed the largest laboratory `B202` capacity of 50 under `HC-05`).
- **Console-only & no auto-email:** The system is a stand-alone console application without a GUI or database, and exports `.txt` email drafts rather than sending emails automatically.
- **Single summary export file:** Option 8 writes scheduled and unscheduled sessions to `docs/final/timetable_output.txt` rather than separate per-year files.

## Documents
- **SRS:** `docs/requirements/SRS-final.pdf`
- **SDD & Diagrams:** `docs/design/SDD-Final.pdf`
- **Test Results:** `docs/testing/Test-Results-Final.pdf`
- **Sample Timetable Output:** `docs/final/timetable_output.txt`
- **Sample Classroom Request Emails:** `docs/final/classroom_requests.txt`

## Demo Video
- **Demo Video (max 5 minutes):** [Watch Demo Video (Google Drive)](https://drive.google.com/file/d/1P2wxVGhDwYBpuHTki8KKR8CQrlA2p1Ro/view?usp=sharing)
