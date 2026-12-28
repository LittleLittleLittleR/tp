# HireBase

[![CI Status](https://github.com/AY2627S1-CS2103T-T12-1/tp/workflows/Java%20CI/badge.svg)](https://github.com/AY2627S1-CS2103T-T12-1/tp/actions)

**HireBase is a desktop app for tech recruiters who manage many candidates at once.** You type short commands and see
the results in a graphical window, so filtering a pipeline, moving five candidates to the next stage or booking an
interview each takes one line instead of a series of clicks.

![HireBase showing the sample candidates](docs/images/Ui.png)

## Who it is for

HireBase suits a recruiter who works alone on their own laptop, handles dozens of candidate updates a day across several
technical roles, and types fast. All data stays on that computer in one readable JSON file: there is no server and no
account.

## What it does

| Task | Example command |
| --- | --- |
| Record a candidate with skills, target role and priority | `add candidate n/Amy Tan p/91234567 e/amy.tan@example.com a/Singapore s/Java r/Backend Engineer priority/3` |
| Filter by skill, role, interview stage and priority | `list candidates s/Java stage/SCREENING priority/3` |
| Search by name or email | `find alex berniceyu@example.com` |
| Update the interview stage of several candidates | `accept candidate 1 3 5` |
| Keep screening notes | `note 1 Strong system-design round` |
| Track job openings and their required skills | `add job t/QA Engineer d/Engineering desc/Own release testing s/Java` |
| Schedule interviews, with a warning when events overlap | `add event n/Interview with Alex from/05/11/2026 14:00 to/05/11/2026 15:00 c/1` |
| See today's, this week's or this month's events | `view calendar period/month upcoming/true` |

Every candidate, job opening and event has a permanent ID, so `accept candidate 3` always means the same person, even
while the list is filtered.

**Reuse past candidates.** When you add a job opening with required skills, HireBase lists previously rejected candidates
who have at least one of those skills.

![Adding a job opening lists a rejected candidate with matching skills](docs/images/job-shortlist.png)

**See your schedule.** The Calendar tab shows the current day, week or month, and can show only cancelled or only
upcoming events.

![Calendar tab showing one week of events](docs/images/calendar-week.png)

The [User Guide](docs/UserGuide.md) explains every command, and ends with a
[command summary](docs/UserGuide.md#command-summary).

## Run it

You need Java 25. Check with `java -version`.

**From a release:** download the latest JAR file from the
[releases page](https://github.com/AY2627S1-CS2103T-T12-1/tp/releases), put it in an empty folder, and run
`java -jar hirebase.jar` in that folder.

**From source:** the Gradle wrapper downloads everything else, including JavaFX.

```
git clone https://github.com/LittleLittleLittleR/tp.git
cd tp
./gradlew run
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

HireBase opens with six sample candidates. Try `list candidates s/Java`, then `clear` when you are ready to enter your
own data. In the folder that you run it from, it creates `preferences.json` when it starts, and `data/hirebase.json`
after the first command that saves data.

## Build and test

| Command | What it does |
| --- | --- |
| `./gradlew shadowJar` | Builds the runnable JAR file, `build/libs/hirebase.jar` |
| `./gradlew test` | Runs the automated tests |
| `./gradlew check` | Runs the tests and the Checkstyle code style checks |

Some tests open JavaFX windows. On Linux without a display, run them with `xvfb-run ./gradlew check`.

## How it is built

HireBase uses Java 25, JavaFX for the window, Jackson for JSON, and JUnit 5 for tests. Gradle builds it, and the
included GitHub Actions workflow is set up to test each push on Linux, macOS and Windows.

```mermaid
flowchart LR
    User([Recruiter]) -->|types a command| UI
    UI -->|passes on the text| Logic
    Logic -->|reads and changes| Model
    Logic -->|saves through| Storage
    Storage <--> File[(data/hirebase.json)]
    UI -.->|observes| Model
```

| Location | Contents |
| --- | --- |
| `src/main/java/seedu/hirebase/ui` | JavaFX window, tabs and cards (layouts are in `src/main/resources/view`) |
| `src/main/java/seedu/hirebase/logic` | Command parsers and commands |
| `src/main/java/seedu/hirebase/model` | Candidates, job openings, events and the calendar |
| `src/main/java/seedu/hirebase/storage` | Reading and writing the JSON files |
| `src/test` | Automated tests and test data |
| `docs` | Guides, PlantUML diagram sources and images |

For developers:

* [Setting up](docs/SettingUp.md): get the project running in your IDE or terminal.
* [Developer Guide](docs/DeveloperGuide.md): architecture, design decisions, requirements and manual test cases.
* [Testing](docs/Testing.md), [DevOps](docs/DevOps.md) and [documentation](docs/Documentation.md) guides.

## Limitations and plans

* The calendar cannot yet move to another week or month. Use `view event EVENT_ID` to read an event outside the current
  period.
* Event reminders, resume links, archiving, sorting by priority and recruitment statistics are planned, not implemented.
  See the [user stories](docs/DeveloperGuide.md#user-stories).

## Credits

HireBase was built by a [team of five](docs/AboutUs.md) for a software engineering course at the National University of
Singapore. The team also publishes the guides on its [project website](https://AY2627S1-CS2103T-T12-1.github.io/tp/).

**Acknowledgements**

This project is based on the AddressBook-Level3 project created by the [SE-EDU initiative](https://se-education.org).
The Developer Guide lists [all acknowledgements](docs/DeveloperGuide.md#acknowledgements).

HireBase is available under the [MIT License](LICENSE).
