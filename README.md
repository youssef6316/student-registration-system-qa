# Student Registration System — Software Testing & QA Portfolio

A comprehensive, end-to-end **Software Testing & Quality Assurance** project conducted on the open-source Java Swing **Student Registration System** (`student-registration-system-java`). This repository documents the complete testing lifecycle—from IEEE-style Test Planning and multi-technique Test Design (Black-Box, White-Box, Data-Flow) through Manual Execution, JUnit 5 + H2 Test Automation with JaCoCo coverage analysis, and AI-Assisted Testing evaluation.

---

## Repository Structure

```text
.
├── LICENSE                                         # MIT License (SUT + Testing Suite dual attribution)
├── README.md                                       # Project overview & navigation hub
├── .gitignore                                      # Excludes target/, .idea/, *.iml, and OS clutter
├── docs/
│   ├── reference/                                  # Course specification & reference assets
│   │   ├── SW-Testing Project.pdf
│   │   └── ASU.jpg
│   └── deliverables/                               # All 8 project deliverables
│       ├── 01-test-plan/
│       │   └── P1_Test_Plan.pdf
│       ├── 02-black-box-test-design/
│       │   └── P2_Test_Design_Part1.pdf
│       ├── 03-white-box-test-design/
│       │   └── P3_Test_Design_Part2.pdf
│       ├── 04-data-flow-test-design/
│       │   └── P4_Test_Design_Part3.pdf
│       ├── 05-manual-testing/
│       │   ├── P5_Manual_Testing.pdf
│       │   ├── Manual_Testing_Execution_Runbook.md
│       │   └── Manual Testing Batches/             # 61 screenshot artifacts across Batch1, Batch2, Batch3
│       ├── 06-automation-testing/
│       │   ├── P6_Automation_Testing.pdf
│       │   └── Screenshots/                        # IDE, JUnit, E2E, and JaCoCo coverage screenshots
│       ├── 07-ai-assisted-testing/
│       │   └── P7_AI_Assisted_Testing_and_Evaluation.pdf
│       └── 08-project-reports/                     # Final project report and presentation
└── student-registration-system-java/               # System Under Test (SUT) + Maven JUnit 5 Test Suite
    ├── pom.xml                                     # Maven build (Java 17, JUnit 5.11.4, H2 2.2.224, JaCoCo 0.8.12)
    ├── README.md                                   # Original upstream SUT README
    ├── Screenshots.pdf                             # Original upstream SUT screenshots
    ├── Images/                                     # Original upstream UI screenshots
    ├── student_reg/                                # Java Swing SUT source & NetBeans forms
    └── src/test/java/                              # Automated JUnit 5 tests, Swing helpers & H2 JDBC shim
```

---

## Deliverables Index

|   #   | Deliverable                          | Scope & Highlights                                                                                               | Artifact                                                                                                                                                                                                                                                                            |
| :---: | :----------------------------------- | :--------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1** | **Test Plan**                        | Scope, test strategy, risk register, entry/exit criteria, schedule, and resource planning                        | [P1_Test_Plan.pdf](./docs/deliverables/01-test-plan/P1_Test_Plan.pdf)                                                                                                                                                                                                               |
| **2** | **Black-Box Test Design**            | Equivalence Partitioning, Boundary Value Analysis, Decision Tables, and State Transition tests (`TC-01`–`TC-34`) | [P2_Test_Design_Part1.pdf](./docs/deliverables/02-black-box-test-design/P2_Test_Design_Part1.pdf)                                                                                                                                                                                   |
| **3** | **White-Box Test Design**            | Control-flow graphs, statement/branch/condition coverage test cases (`TC-WB-01`–`TC-WB-26`)                      | [P3_Test_Design_Part2.pdf](./docs/deliverables/03-white-box-test-design/P3_Test_Design_Part2.pdf)                                                                                                                                                                                   |
| **4** | **Data-Flow Test Design**            | Def-Use chains, All-Defs / All-Uses criteria test cases (`TC-DF-01`–`TC-DF-26`)                                  | [P4_Test_Design_Part3.pdf](./docs/deliverables/04-data-flow-test-design/P4_Test_Design_Part3.pdf)                                                                                                                                                                                   |
| **5** | **Manual Testing & Execution**       | Execution of all **86 test cases** across 3 sequential DB batches with **61 screenshot proofs**                  | [P5_Manual_Testing.pdf](./docs/deliverables/05-manual-testing/P5_Manual_Testing.pdf) · [Execution Runbook](./docs/deliverables/05-manual-testing/Manual_Testing_Execution_Runbook.md) · [Batches](./docs/deliverables/05-manual-testing/Manual%20Testing%20Batches/)                |
| **6** | **Automation Testing & Coverage**    | JUnit 5 + Swing GUI automation, in-memory H2 (MySQL mode) test harness, JaCoCo coverage                          | [P6_Automation_Testing.pdf](./docs/deliverables/06-automation-testing/P6_Automation_Testing.pdf) · [Screenshots](./docs/deliverables/06-automation-testing/Screenshots/) · [Test Suite](./student-registration-system-java/src/test/java/)                                          |
| **7** | **AI-Assisted Testing & Evaluation** | Evaluation of AI-assisted test generation, defect discovery, and productivity impact                             | [P7_AI_Assisted_Testing_and_Evaluation.pdf](./docs/deliverables/07-ai-assisted-testing/P7_AI_Assisted_Testing_and_Evaluation.pdf)                                                                                                                                                   |
| **8** | **Project Reports & Presentation**   | Final QA assessment and release recommendations                                                                  | [Report](./docs/deliverables/08-project-reports/P8_Final_Project_Report.pdf) · [PowerPoint](./docs/deliverables/08-project-reports/presentation/P8_Student_Registration_QA.pptx) · [Slides PDF](./docs/deliverables/08-project-reports/presentation/P8_Student_Registration_QA.pdf) |

---

## Automated Test Suite (Deliverable 6)

The automated test suite lives inside `student-registration-system-java/` and uses **Maven**, **JUnit Jupiter 5.11.4**, **H2 Database 2.2.224** (in `MODE=MySQL`), and **JaCoCo 0.8.12**.

### Prerequisites

- **Java Development Kit (JDK):** 17+
- **Apache Maven:** 3.8+

### Running Tests & Generating Coverage Reports

```powershell
cd student-registration-system-java
mvn test
```

To run the full verification lifecycle and generate the **JaCoCo** HTML coverage report:

```powershell
cd student-registration-system-java
mvn verify
```

After `mvn verify`, open `student-registration-system-java/target/site/jacoco/index.html` in a browser to inspect line and branch coverage across all 6 SUT Swing classes (`logIn_frame`, `register`, `student_tab`, `enroll`, `view_edit_info`, `faculty_tab`).

### Test Suite Components (`student-registration-system-java/src/test/java/`)

- `student_reg/LoginTest.java` — Authentication, role-check, and SQL injection boundary tests
- `student_reg/RegistrationTest.java` — Input validation, BVA, duplicate ID, and registration persistence tests
- `student_reg/ProfileTest.java` — Profile viewing, editing, and persistence defect tests
- `student_reg/EnrollmentTest.java` — Academic period progression, syllabus, and enrollment commit tests
- `student_reg/WorkflowE2ETest.java` — End-to-end multi-screen Swing user journeys
- `student_reg/SwingTestSupport.java` & `TestDatabaseSupport.java` — Headless/non-blocking Swing dialog & H2 fixture utilities
- `student_reg/KnownDefect.java` — Custom annotation tagging tests that expose known SUT defects
- `com/mysql/cj/jdbc/Driver.java` — Lightweight JDBC shim delegating MySQL driver loads to H2 during automated runs

---

## Manual Testing Execution (Deliverable 5)

For reproducing manual test execution against a live MySQL instance, follow the step-by-step fixture setup and batch sequence in:

- [Manual_Testing_Execution_Runbook.md](./docs/deliverables/05-manual-testing/Manual_Testing_Execution_Runbook.md)

---

## Attribution & License

- **System Under Test (SUT):** Originally created by **Honesto E. Vicente** ([hozestooo/student-registration-system-java](https://github.com/hozestooo/student-registration-system-java)) under the **MIT License**.
- **Testing Suite, Deliverables & Documentation:** Created by **Youssef Yacoub** as part of the _SW Testing_ course project.
- Licensed under the [MIT License](./LICENSE).
