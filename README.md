# Department Course Timetable Management System
A console-based Java application that automatically generates weekly timetables, checks constraints, and manages scheduling conflicts for university departments.

## Team
| Name | GitHub |
| --- | --- |
| Efe Can | [@efe-can-dev] |
| Eren Türker | [@ErenTurker0] |

## Requirements
- Java 21 (or later)
- External libraries: None (Standard Java libraries only)

## How to Compile and Run
From the repository root (using terminal):
```bash
javac -d out src/*.java
java -cp out Main
```
If you use an IDE (like IntelliJ IDEA): 
Mark the `src` folder as "Sources Root" and run `Main.java` directly.

## Input Files
| File | Format | Content |
| --- | --- | --- |
| data/courses.csv | CSV | Courses and curriculum |
| data/instructors.txt | TXT | Instructor availability |
| data/rooms.csv | CSV | Rooms and laboratories |
| data/constraints.txt | TXT | Special scheduling requests |
The file formats are described in Section 5 of the SRS.

## Using the Application
| Menu option | What it does |
| --- | --- |
| 1 | Load input data |
| 2 | Generate timetable automatically |
| 0 | Exit |
*(Note: Full functionality will be implemented in later versions)*

## Outputs
Generated files are saved in `output/`: timetables, unscheduled sessions report, classroom request emails.

## Repository Structure
    docs/requirements/   SRS versions
    docs/design/         SDD versions and diagram source files
    docs/testing/        Test results
    docs/checkpoints/    Checkpoint reports
    data/                Input files
    src/                 Java source code
    output/              Generated timetables and emails

## Versions
| Version | Tag | Date | Summary |
| --- | --- | --- | --- |
| Code v1 | code-v1 | 08.11.2026 | Project skeleton and main menu |
| Code v2 | code-v2 | [Planned] | Input file processing |
| Code v3 | code-v3 | [Planned] | Initial scheduling algorithm |
| Code v4 | code-v4 | [Planned] | Core scheduling (Checkpoint 2) |
| Code v5 | code-v5 | [Planned] | Advanced constraints |
| Code v6 | code-v6 | [Planned] | Outputs and error correction |
| Final | final | [Planned] | Final release (Checkpoint 3) |

## Known Limitations
- The scheduling algorithm and file parsing are currently placeholders for Code v1.

## Documents
- SRS: `docs/requirements/`
- SDD: `docs/design/`
- Test results: `docs/testing/Test-Results.pdf`