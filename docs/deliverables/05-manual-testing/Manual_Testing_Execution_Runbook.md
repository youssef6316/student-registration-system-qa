# Manual Testing Execution Runbook v2 — Student Registration System

> **Scope:** All **86 test cases** (`34` Black-Box `TC-01`–`TC-34`, `26` White-Box `TC-WB-01`–`TC-WB-26`, `26` Data-Flow `TC-DF-01`–`TC-DF-26`) grouped into **4 sequential batches** by shared DB/server state so you never have to backtrack or repeatedly reset MySQL.
>
> **Legend:**
>
> - `[TC-xx / TC-WB-yy / TC-DF-zz]` — Execute this GUI action **once**; it satisfies all listed IDs.
> - `📸 [TAKE SCREENSHOT: filename.png]` — Capture visual evidence immediately at this step.
> - `⚠️ ACTUAL BUG` — Known code defect you should expect to observe and screenshot.

---

## Batch 0: One-Time Environment & MySQL Fixture Setup

### 1. Database Configuration & App Launch Command

Source inspection across all 6 Java classes (`logIn_frame`, `register`, `student_tab`, `enroll`, `view_edit_info`, `faculty_tab`) confirms **no hard-coded credentials or database name** exist in the code—every class reads:

- `System.getenv("DB_URL")` (e.g., `jdbc:mysql://localhost:3306/student_reg` or `jdbc:mysql://localhost:3306/mysql`)
- `System.getenv("DB_USER")`
- `System.getenv("DB_PASSWORD")`

> **Deliverable 5 Note (`R-02`):** This build already remediated the hard-coded `root` credential half of `P1` Risk `R-02` via `System.getenv(...)`, while the **plaintext password storage & display** half (`view_edit_info` showing plaintext password) remains unfixed.

Set the environment variables and launch `student_reg.logIn_frame` (replace `<path-to-mysql-connector>` with your `mysql-connector-java-8.0.29.jar` or `mysql-connector-j-8.x.jar` path):

**PowerShell (Windows):**

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/student_reg"
$env:DB_USER = "root"
$env:DB_PASSWORD = "<your_mysql_password>"
java -cp "student-registration-system-java/out/production/student-registration-system-java;<path-to-mysql-connector>\mysql-connector-java-8.0.29.jar" student_reg.logIn_frame
```

**Bash / Git Bash:**

```bash
export DB_URL="jdbc:mysql://localhost:3306/student_reg"
export DB_USER="root"
export DB_PASSWORD="<your_mysql_password>"
java -cp "student-registration-system-java/out/production/student-registration-system-java:<path-to-mysql-connector>/mysql-connector-java-8.0.29.jar" student_reg.logIn_frame
```

### 2. Schema Verification & Fixture Seeding (Run Once in MySQL Workbench / CLI)

```sql
USE student_reg;

-- 1. Verify tables and schema (also reveals max column length L for TC-15)
SHOW TABLES;
DESCRIBE student_registration;
SHOW COLUMNS FROM student_registration LIKE 'last_name';

-- 2. Clean previous test fixtures
DELETE FROM student_registration
WHERE id IN ('2300001','2300002','2300003','2300004','2300005','2300006','2300007','2300008','9999999',
             '2300100','2300101','2300102','2300103','2300104','2300001_tmp')
   OR id = ''
   OR id LIKE '23009%';

-- 3. Insert U1-U8 (all use password 'Pass@123'; U9 '9999999' stays absent)
INSERT INTO student_registration
(id, password, access_type, last_name, first_name, middle_name, sex, course, dept,
 enrolling_status, plm_email, personal_email, contact_number, last_edit,
 current_year, current_sem, enroll_year, enroll_sem)
VALUES
('2300001','Pass@123',1,'Santos','Juan','Cruz','Male','BSCpE','CET',0,
 'juan.santos@plm.edu.ph','juan@gmail.com','09171234561','11-25-2026','Year 1','1st Semester',NULL,NULL),
('2300002','Pass@123',1,'Reyes','Maria','Clara','Female','BSCpE','CET',0,
 'maria.reyes@plm.edu.ph','maria@gmail.com','09171234562','11-25-2026','Year 2','2nd Semester',NULL,NULL),
('2300003','Pass@123',1,'Lim','Carlo','Tan','Male','BSCpE','CET',0,
 'carlo.lim@plm.edu.ph','carlo@gmail.com','09171234563','11-25-2026','Year 3','2nd Semester',NULL,NULL),
('2300004','Pass@123',1,'Gomez','Ana','Luna','Female','BSCpE','CET',0,
 'ana.gomez@plm.edu.ph','ana@gmail.com','09171234564','11-25-2026','Year 3','Summer (For Year 3 only)',NULL,NULL),
('2300005','Pass@123',1,'Torres','Mark','Lee','Male','BSCpE','CET',0,
 'mark.torres@plm.edu.ph','mark@gmail.com','09171234565','11-25-2026','Year 4','2nd Semester',NULL,NULL),
('2300006','Pass@123',1,'Diaz','Sofia','Ramos','Female','BSCpE','CET',1,
 'sofia.diaz@plm.edu.ph','sofia@gmail.com','09171234566','11-25-2026','Year 1','2nd Semester','Year 1','2nd Semester'),
('2300007','Pass@123',2,'Bautista','Elena','Vega','Female','BSCpE','CET',0,
 'elena.bautista@plm.edu.ph','elena@gmail.com','09171234567','11-25-2026','Year 2','1st Semester',NULL,NULL),
('2300008','Pass@123',1,'Mendoza','Lucas','Ong','Male','BSCpE','CET',2,
 'lucas.mendoza@plm.edu.ph','lucas@gmail.com','09171234568','11-25-2026','Year 1','1st Semester',NULL,NULL);

-- 4. Verify bscpe_syllabus has >= 1 row for ALL 9 valid periods:
--    Year 1-4 (1st Semester, 2nd Semester) + Year 3 Summer (For Year 3 only)
SELECT year, semester, COUNT(*) AS subject_count
FROM bscpe_syllabus
GROUP BY year, semester
ORDER BY year, semester;
```

> **Fallback:** If any of the 9 periods is missing from `bscpe_syllabus`, insert at least 1 syllabus row for that period before starting Batch 1 (otherwise Steps 22–27 will silently show empty tables).

---

## Batch 1: Read-Only & Validation Checks (Clean DB State)

> **Covers:** `TS-01`–`04`, `TS-06`–`07`, `TS-09`–`13` + matching `TC-WB` & `TC-DF` cases.  
> **Rule:** Do **NOT** click `ENROLL` or `DONE` in this batch.

### 1. Batch Setup / Pre-Check

- Confirm `student_registration` has `U1`–`U8` in their clean Batch 0 state.
- Launch `logIn_frame`.

### 2. Step-by-Step Action Checklist

#### A. Login Validation & Role Routing (`logIn_frame`)

1. **[TC-02]** Enter ID `2300001`, password `Wrong@999` → click **Login**.
   - **Look for:** Dialog `"Unsuccessful login. Please recheck input."`; both fields cleared; stays on Login.
   - 📸 `[TAKE SCREENSHOT: B1_TC02_login_wrong_password.png]`
2. **[TC-03 / TC-WB-03 / TC-DF-03]** Enter ID `9999999`, password `Pass@123` → click **Login**.
   - **Look for:** Same error dialog `"Unsuccessful login. Please recheck input."`; `user` and `password` cleared.
   - 📸 `[TAKE SCREENSHOT: B1_TC03_login_no_match.png]`
3. **[TC-04]** Leave both fields empty (`""`) → click **Login**.
   - **Look for:** Error dialog `"Unsuccessful login. Please recheck input."`; stays on Login.
4. **[TC-05]** Enter ID `2300001`, password `pass@123` (lowercase `p`) → click **Login**.
   - **Look for:** Expected: rejected (case-sensitive). `⚠️ ACTUAL BUG (R-02):` MySQL default collation accepts lowercase `pass@123` and logs in! Screenshot, then click **Logout**.
   - 📸 `[TAKE SCREENSHOT: B1_TC05_login_case_sensitivity_bug.png]`
5. **[TC-06 / TC-WB-02 / TC-DF-02]** Enter `U7` (`2300007` / `Pass@123`, `access_type=2`) → click **Login**.
   - **Look for:** Welcome dialog `"Successful login. Welcome 2300007"`, then `"Error in accessing database"`. `⚠️ ACTUAL BUG (R-04):` `faculty_tab` is unreachable and fields remain populated.
   - 📸 `[TAKE SCREENSHOT: B1_TC06_non_student_role_error.png]`
6. **[TC-01 / TC-WB-01 / TC-DF-01]** Enter `U1` (`2300001` / `Pass@123`) → click **Login**.
   - **Look for:** `"Successful login. Welcome 2300001"` → `student_tab` opens showing ID `2300001`; Login closes.
   - 📸 `[TAKE SCREENSHOT: B1_TC01_login_success_welcome.png]`
7. **[TC-19 (U1) / TC-20 / TC-DF-26]** On `student_tab` for `U1`:
   - **Look for:** ID `2300001`, name `Santos, Juan Cruz`, dept `CET`, status `"Not Enrolled"`, date `MM-dd-yyyy`, banner shown.
   - 📸 `[TAKE SCREENSHOT: B1_TC19_student_menu_not_enrolled.png]` _(Capture **immediately** upon arriving on `student_tab`, before clicking any navigation buttons.)_
   - **Navigation check (`TC-20`):** Click **Enroll** → click **Back**. _(Note: `view_edit_info` has **no `Back` button**—returning requires clicking **`DONE`**, which triggers `doneActionPerformed()` silently without modifying DB due to `WB-DEF-04`. Either click **View My Profile** → **`DONE`** without editing fields, or defer the `TC-20` Profile-return round-trip until Batch 2.)_ Finally click **Logout**.
8. **[TC-07]** Back on `logIn_frame`: type any text in ID and password → click **Reset** → click **"Not yet registered? Click here"**.
   - **Look for:** Reset empties both fields; link opens `register` form and closes Login.

#### B. Registration Validation, Reset & Back (`register`)

> ⚠️ **Note for `TC-10`, `TC-11`, `TC-13`–`TC-17`:** Because `register.java` has **no** validation other than password equality (`R-05`), clicking **Confirm** inserts a row into MySQL. Use disposable IDs (`2300901`–`2300908`) and **always** perform the **Clean Reopen** steps below so `Reset` bleed (`WB-DEF-01`) never contaminates subsequent cases.

9. **[TC-09 / TC-WB-06 / TC-DF-06]** Fill `R1` data (`2300100`, Hassan, Omar, Ali, Male, `omar.hassan@gmail.com`, `01012345678`, Year 1, 1st Semester, `omar.hassan@plm.edu.ph`), Password `Test@1234`, Confirm `Test@1235` → click **Confirm**.
   - **Look for:** Dialog `"Password and Confirm password is not the same."`; no DB insert; fields retain values.
   - 📸 `[TAKE SCREENSHOT: B1_TC09_password_mismatch.png]`
10. **[TC-18 / TC-WB-12]** With fields populated from Step 9, click **Reset**.
    - **Look for:** `⚠️ ACTUAL BUG (WB-DEF-01 / DF-DEF-03):` `"Successful reset of input"` pops up, 7 fields clear, but **`userId`, `confirm_password`, `sex` radio, `year`, and `semester` remain populated!**
    - 📸 `[TAKE SCREENSHOT: B1_TC18_reset_incomplete_bug.png]`
11. **[TC-10]** **Clean Reopen:** Click **Back** → **"Not yet registered? Click here."** (clears stale `Reset` bleed). Enter disposable ID `2300901` + valid fields, leave Password and Confirm **both empty** (`""`) → click **Confirm**.
    - **Look for:** `⚠️ ACTUAL BUG (R-05):` Accepted without password-required error; `"You have successfully registered..."` shown.
    - 📸 `[TAKE SCREENSHOT: B1_TC10_empty_password_accepted_bug.png]`
12. **[TC-11]** **Clean Reopen:** Click **Back** → **"Not yet registered? Click here."** Leave **all** fields empty (`""`) → click **Confirm**.
    - **Look for:** `⚠️ ACTUAL BUG (R-05):` Accepted with empty fields (inserts `id=''`).
    - 📸 `[TAKE SCREENSHOT: B1_TC11_all_empty_accepted_bug.png]`
13. **[TC-13]** Enter ID `2300902` + valid fields, invalid personal e-mail `omar@` (or `omar.gmail.com`) → click **Confirm**.
    - **Look for:** `⚠️ ACTUAL BUG (R-05):` No e-mail format check; accepted.
    - 📸 `[TAKE SCREENSHOT: B1_TC13_invalid_email_accepted_bug.png]`
14. **[TC-14]** Enter ID `2300903` + valid fields, invalid contact `abc123` (or `0101234` / 25 digits) → click **Confirm**.
    - **Look for:** `⚠️ ACTUAL BUG (R-05):` No numeric/length check; accepted.
    - 📸 `[TAKE SCREENSHOT: B1_TC14_invalid_contact_accepted_bug.png]`
15. **[TC-15]** Enter ID `2300904` + valid fields, test `last_name` with length `L-1`, `L`, `L+1` (`A` repeated; use `2300905`, `2300906` for `L`, `L+1`) → click **Confirm**.
    - **Look for:** `L-1` and `L` succeed; `L+1` throws raw `"Error"` dialog from MySQL `Data too long` exception instead of a friendly validation message.
    - 📸 `[TAKE SCREENSHOT: B1_TC15_bva_length_L_plus_1_error.png]`
16. **[TC-16]** **Clean Reopen:** Click **Back** → **"Not yet registered? Click here."** (ensures `sex` radio group is unselected). Enter ID `2300907` + valid fields, select **no sex radio** → click **Confirm**.
    - **Look for:** `⚠️ ACTUAL BUG (R-05 / WB-DEF-02):` No prompt; silently registers as `"Female"`.
    - 📸 `[TAKE SCREENSHOT: B1_TC16_no_sex_selected_accepted_bug.png]`
17. **[TC-17]** Enter ID `2300908` + valid fields, select `Year 1` + `Summer (For Year 3 only)` → click **Confirm**.
    - **Look for:** `⚠️ ACTUAL BUG (R-05):` Invalid Year/Semester combination accepted.
    - 📸 `[TAKE SCREENSHOT: B1_TC17_invalid_year_sem_accepted_bug.png]`
18. **[TC-18 (Back)]** Click **Back** → verify return to `logIn_frame`.

#### C. Profile View (`view_edit_info`) — Read-Only

19. **[TC-21 / TC-WB-22 / TC-DF-20 (U1)]** Login as `U1` (`2300001`) → click **View My Profile**.
    - **Look for:** All fields populated; Status = `"Not Enrolled"`; Subject table empty. Return to Menu → **Logout**.
    - 📸 `[TAKE SCREENSHOT: B1_TC21_profile_not_enrolled.png]`
20. **[TC-19 (U6) / TC-22 / TC-WB-23 / TC-WB-26 / TC-DF-20 (U6) / TC-DF-24]** Login as `U6` (`2300006`) → check Menu shows `"Enrolled"` → click **View My Profile**.
    - **Look for:** Status = `"Enrolled"`; Subject table lists `Year 1, 2nd Semester` subjects (`code`, `title`, `units`, `precoreq`) matching `bscpe_syllabus`.
    - **Code Audit (`TC-DF-24` / `DF-DEF-01`):** Also inspect/capture `enroll.java:374` (`showTable()`) confirming dead local array `String arr_year[] = {"Year ", "Year 2", "Year 3", "Year 4"};` is never referenced.
    - 📸 `[TAKE SCREENSHOT: B1_TC22_profile_enrolled_syllabus.png]`
    - 📸 `[TAKE SCREENSHOT: B1_TCDF24_enroll_dead_arr_year_DFDEF01.png]`
    - Return to Menu (`DONE`) → click **Logout**.
21. **[TC-WB-24 / TC-DF-21]** Login as `U8` (`2300008`, `enrolling_status = 2`) → click **View My Profile**.
    - **Look for:** `⚠️ ACTUAL BUG (DF-DEF-04):` Status label remains `"-"`. Return (`DONE`) → **Logout**.
    - 📸 `[TAKE SCREENSHOT: B1_TCWB24_profile_status_undefined.png]`

#### D. Next-Period Enrollment Preview (`enroll`) — Read-Only (DO NOT click `ENROLL`)

22. **[TC-26 / TC-WB-17 / TC-DF-15]** Login as `U1` (`2300001`, `Year 1 / 1st Sem`) → click **Enroll**.
    - **Look for:** Current = `Year 1 / 1st Semester`; Next = `Year 1 / 2nd Semester`; Title `"BELOW ARE YOUR SUBJECTS FOR Year 1 - 2nd Semester"`; table populated. Click **Back** → **Logout**.
    - 📸 `[TAKE SCREENSHOT: B1_TC26_enroll_preview_Y1S1.png]`
23. **[TC-WB-14 / TC-DF-17 (U6)]** Login as `U6` (`2300006`, `Year 1 / 2nd Sem`) → click **Enroll**.
    - **Look for:** Next = `Year 2 / 1st Semester`; Year 2 1st Sem subjects listed. Click **Back** → **Logout**.
24. **[TC-27 / TC-WB-19 / TC-DF-17 (U2)]** Login as `U2` (`2300002`, `Year 2 / 2nd Sem`) → click **Enroll**.
    - **Look for:** Next = `Year 3 / 1st Semester`; Year 3 1st Sem subjects listed. Click **Back** → **Logout**.
    - 📸 `[TAKE SCREENSHOT: B1_TC27_enroll_preview_Y2S2_to_Y3S1.png]`
25. **[TC-28 / TC-WB-16 / TC-DF-14]** Login as `U3` (`2300003`, `Year 3 / 2nd Sem`) → click **Enroll**.
    - **Look for:** Next = `Year 3 / Summer (For Year 3 only)`; Summer subjects listed. Click **Back** → **Logout**.
    - 📸 `[TAKE SCREENSHOT: B1_TC28_enroll_preview_Y3S2_to_Summer.png]`
26. **[TC-29 / TC-WB-13 / TC-DF-12]** Login as `U4` (`2300004`, `Year 3 / Summer`) → click **Enroll**.
    - **Look for:** Next = `Year 4 / 1st Semester`; Year 4 1st Sem subjects listed. Click **Back** → **Logout**.
    - 📸 `[TAKE SCREENSHOT: B1_TC29_enroll_preview_Summer_to_Y4S1.png]`
27. **[TC-30 (Preview) / TC-WB-15 / TC-DF-13]** Login as `U5` (`2300005`, `Year 4 / 2nd Sem`) → click **Enroll**.
    - **Look for:** Next = `Graduated / N/A`; subject table empty. _(Do NOT click ENROLL yet — click **Back** → **Logout**; we will click ENROLL in Batch 2!)_
    - 📸 `[TAKE SCREENSHOT: B1_TC30_enroll_preview_graduated.png]`

---

## Batch 2: Database-Mutating & Destructive Cases (Run After Batch 1)

> **Covers:** Registration inserts, duplicate PKs, stale-state Confirm, Profile `DONE` updates, `ENROLL` commits, double-enroll, and SQL injection.

### 1. Batch Setup / Pre-Check (MANDATORY)

Run this **MANDATORY** cleanup in MySQL before starting Batch 2:

```sql
USE student_reg;
DELETE FROM student_registration WHERE id = '' OR id LIKE '23009%';
```

> **Why Mandatory:** `TC-11` in Batch 1 inserted a row with `id = ''`. Because `''` sorts lexicographically before `'2300001'`, leaving `id = ''` in the table will hijack the `TC-33` SQL-injection login bypass (`' OR '1'='1' -- `) and log in as the empty row instead of `U1`.

### 2. Step-by-Step Action Checklist

#### A. Registration Inserts, Duplicate PK & Injection (`register`)

1. **[TC-08 / TC-WB-07 / TC-WB-08 / TC-DF-07 / TC-DF-08]** Open Registration → inspect the `Course` dropdown (`register.java:269` only populates `"BSCpE"`). Enter `R1` (`2300100`, `Hassan`, `Omar`, `Ali`, **Male**, `omar.hassan@gmail.com`, `01012345678`, `Year 1`, `1st Semester`, `omar.hassan@plm.edu.ph`, Password = Confirm = `Test@1234`) → click **Confirm**.
   - **Look for:** Dialog `"You have successfully registered. You may now login"`; 9 text fields cleared.
   - **Verify `DF-DEF-04` in MySQL:**
     ```sql
     SELECT id, course, dept, enrolling_status, enroll_year, enroll_sem, last_edit
     FROM student_registration WHERE id = '2300100';
     ```
     Confirm `course = 'BSCpE'` (hard-coded literal in `register.java:695`, never reads `course.getSelectedItem()`), `access_type=1`, `dept='CET'`, `enrolling_status=0`.
   - 📸 `[TAKE SCREENSHOT: B2_TC08_register_success_R1.png]`
2. **[TC-12 / TC-WB-11 / TC-DF-10]** Enter existing ID `2300001` + valid `R1` details & matching passwords → click **Confirm**.
   - **Look for:** Dialog `"Error"` (`MySQLIntegrityConstraintViolationException`); no second row; fields NOT cleared. (`⚠️` Expected clearer `"User ID already exists"` message).
   - 📸 `[TAKE SCREENSHOT: B2_TC12_duplicate_id_error.png]`
3. **[TC-WB-09 / TC-DF-09 (Female)]** Enter `R2` (`2300101`, `Nabil`, `Sara`, `Adel`, **Female**, valid emails/contact, `Test@1234`) → click **Confirm**.
   - **Look for:** Success dialog; DB row `sex = 'Female'`.
4. **[TC-WB-10 / TC-DF-09 (Unselected)]** **Clean Reopen:** Click **Back** → **"Not yet registered? Click here."** Enter ID `2300102` + valid fields, leave **both** Male/Female unselected → click **Confirm**.
   - **Look for:** `⚠️ ACTUAL BUG (WB-DEF-02):` Silently inserts `sex = 'Female'`.
   - **Verify in MySQL:** Run `SELECT id, sex FROM student_registration WHERE id = '2300102';` and capture the query result showing `'Female'`.
   - 📸 `[TAKE SCREENSHOT: B2_TCWB10_mysql_sex_female_fallback.png]`
5. **[TC-DF-11]** Populate `R1` with ID `2300103` → click **Reset** → re-enter ONLY `input_password = "Test@1234"` (leave `userId` and `confirm_password` untouched) → click **Confirm**.
   - **Look for:** `⚠️ ACTUAL BUG (DF-DEF-03):` Confirm succeeds using stale `userId = "2300103"`, `confirm_password = "Test@1234"`, and stale `sex`/`year`/`semester`!
   - 📸 `[TAKE SCREENSHOT: B2_TCDF11_stale_reset_submit_bug.png]`
6. **[TC-34]** **Clean Reopen:** Click **Back** → **"Not yet registered? Click here."** Enter ID `2300104`, First Name `a' OR '1'='1` + valid remaining fields → click **Confirm**.
   - **Look for:** `⚠️ ACTUAL BUG (R-01 / WB-DEF-07):` Unescaped quote breaks SQL `INSERT` and shows raw `"Error"` dialog.
   - 📸 `[TAKE SCREENSHOT: B2_TC34_register_sqli_error.png]`
   - Click **Back** to return to `logIn_frame`.

#### B. Profile Contact Update (`view_edit_info.doneActionPerformed`)

7. **[TC-23 / TC-WB-25 / TC-DF-22]** Login as `U1` (`2300001`) → **View My Profile** → edit Personal E-mail to `new.mail@gmail.com` and Contact Number to `01099998888` → click **DONE**.
   - **Look for:** Returns to Student Menu without error dialog. Reopen Profile (or check DB): `⚠️ ACTUAL BUG (R-03 / WB-DEF-04 / WB-DEF-05 / DF-DEF-07):` `UPDATE ... mobile_number` fails silently (`contact_number` is the real column); **old values remain!**
   - 📸 `[TAKE SCREENSHOT: B2_TC23_profile_update_silent_fail_bug.png]`
8. **[TC-24]** Clear Personal E-mail and Contact Number to `""` → click **DONE**.
   - **Look for:** `⚠️ ACTUAL BUG (R-09):` Returns to Menu with no validation error message; old values still remain.
   - 📸 `[TAKE SCREENSHOT: B2_TC24_profile_empty_contact_silent_fail.png]`
9. **[TC-25]** Reopen Profile, set Personal E-mail to `o'brien@mail.com` → click **DONE**.
   - **Look for:** `⚠️ ACTUAL BUG (R-01):` Unescaped apostrophe + `mobile_number` error swallowed silently; returns to Menu without saving.
   - 📸 `[TAKE SCREENSHOT: B2_TC25_profile_apostrophe_silent_fail.png]`

#### C. Enrollment Commit & Double-Enroll (`enroll.enrollActionPerformed`)

10. **[TC-31 / TC-WB-20 / TC-DF-18]** On `U1` Student Menu, click **Enroll** → click **ENROLL**.
    - **Look for:** Dialog `"You have successfully enrolled"`; Student Menu reopens showing `"Enrolled"`; DB `U1` updated to `enroll_year='Year 1', enroll_sem='2nd Semester', enrolling_status=1, last_edit=today`.
    - 📸 `[TAKE SCREENSHOT: B2_TC31_enroll_commit_success.png]`
11. **[TC-32]** Still as `U1`, click **Enroll** again → observe & click **ENROLL**.
    - **Look for:** `⚠️ ACTUAL BUG (R-07):` `ENROLL` never advances `current_year` or `current_sem`, and there is no `"already enrolled"` guard — it **recomputes and overwrites the exact same period (`Year 1 / 2nd Semester`)** and shows `"You have successfully enrolled"` again! Click **Logout**.
    - 📸 `[TAKE SCREENSHOT: B2_TC32_double_enroll_bug.png]`
12. **[TC-30 (ENROLL click)]** Login as `U5` (`2300005`, `Year 4 / 2nd Sem`) → click **Enroll** → click **ENROLL**.
    - **Look for:** `⚠️ ACTUAL BUG (R-07):` Enrollment is NOT blocked; `"You have successfully enrolled"` fires and DB sets `enroll_year='Graduated', enroll_sem='N/A', enrolling_status=1`. Click **Logout**.
    - 📸 `[TAKE SCREENSHOT: B2_TC30_graduated_enroll_bug.png]`

#### D. SQL Injection in Login (`logIn_frame`)

13. **[TC-33 / TC-WB-05 / TC-DF-05]** On `logIn_frame`, enter User ID `' OR '1'='1' -- ` (note trailing space) and any password `x` → click **Login**.
    - **Look for:** `⚠️ CRITICAL BUG (R-01 / WB-DEF-07):` `"Successful login. Welcome ' OR '1'='1' -- "` — bypasses authentication and logs in as `U1` (`2300001`)!
    - 📸 `[TAKE SCREENSHOT: B2_TC33_login_sqli_bypass.png]`
    - Click **Logout** to return to `logIn_frame` before Batch 3A.

---

## Batch 3: Fault-Injection & Negative Environment Cases (Run Last)

> **Covers:** `TC-WB-04`, `TC-WB-18`, `TC-WB-21`, `TC-DF-04`, `TC-DF-16`, `TC-DF-19`, `TC-DF-23`, `TC-DF-25` (zero Java code edits required).

### 3A. MySQL Service Stopped Before Login

1. **Batch Setup:** Stop MySQL Server (`net stop MySQL80` in Admin terminal or Windows Services).
2. **[TC-WB-04 / TC-DF-04]** On `logIn_frame`, enter `2300001` / `Pass@123` → click **Login**.
   - **Look for:** `SQLException` caught → `"Unsuccessful login. Error accessing records"`; `user` and `password` cleared (`con` leaked). Then type text → click **Reset** (clears both) → click **Register** link (`register` opens).
   - 📸 `[TAKE SCREENSHOT: B3_TCWB04_login_db_offline.png]`
3. **Cleanup:** Click **Back** on `register` (returns to `logIn_frame`) and restart MySQL Server before 3B.

### 3B. MySQL Service Stopped Mid-Session (After Screen Load)

1. **Batch Setup:** Ensure MySQL is **running**.
2. **[TC-DF-23]** Login as `U1` (`2300001`) → sit on `student_tab` → **STOP MySQL service** → click **View My Profile** (`showAllInfo()` fails at load time, leaving `return_type = 0`) → click **DONE**.
   - **Look for:** `"Error in accessing database"` dialog; user is trapped on the profile screen (`switch(return_type)` hits `default`).
   - 📸 `[TAKE SCREENSHOT: B3_TCDF23_profile_done_return_type_default.png]`
3. **Restart & Relaunch:** Restart MySQL, close `view_edit_info` (exits JVM due to `EXIT_ON_CLOSE`), and relaunch `logIn_frame` before Step 4.
4. **[TC-WB-21 / TC-DF-19(b)]** Login as `U2` (`2300002`, not enrolled) → click **Enroll** (wait for subjects to load) → **STOP MySQL service** → click **ENROLL**.
   - **Look for:** `⚠️ ACTUAL BUG (WB-DEF-03):` Console prints `"Error in connecting to database"`, **yet GUI still displays `"You have successfully enrolled"`!**
   - 📸 `[TAKE SCREENSHOT: B3_TCWB21_enroll_control_leakage_bug.png]`
5. **Cleanup:** Restart MySQL Server before 3C.

### 3C. Missing `bscpe_syllabus` Table

1. **Batch Setup:** Run in MySQL:
   ```sql
   USE student_reg;
   RENAME TABLE bscpe_syllabus TO bscpe_syllabus_bak;
   ```
2. **[TC-DF-25 (Drop Table)]** Login as `U6` (`2300006`, enrolled) → click **View My Profile**.
   - **Look for:** `⚠️ ACTUAL BUG (WB-DEF-06):` `showTable()` fails and displays copy-paste dialog `"Unsuccessful login. Error accessing records"`!
   - 📸 `[TAKE SCREENSHOT: B3_TCDF25_syllabus_missing_copy_paste_dialog.png]`
3. **Cleanup:** Restore table immediately, then click **DONE** → click **Logout** to return to `logIn_frame`:
   ```sql
   RENAME TABLE bscpe_syllabus_bak TO bscpe_syllabus;
   ```

### 3D. Clean DB-Timing Fault Injection (Zero Java Code Edits)

#### 1. `[TC-DF-19(a)]` Asymmetric `student_tab.id = "-"` vs `loggedIn = "2300003"` (using `U3`)

> _Note: Uses `U3` (`2300003`) because `U3` is still `enrolling_status = 0`, `enroll_year = NULL`, `last_edit = '11-25-2026'` (unlike `U1`, which was enrolled in Batch 2)._

1. On `logIn_frame`, enter `2300003` / `Pass@123` and click **Login**.
2. **While `"Successful login. Welcome 2300003"` is open (BEFORE clicking OK):** run in MySQL:
   ```sql
   USE student_reg;
   UPDATE student_registration SET id = '2300003_tmp' WHERE id = '2300003';
   ```
3. Click **OK** on the Welcome dialog → `student_tab.showPreviewInfo()` gets `rs.next() == false` (`"No record found!"`), leaving `student_tab.id = "-"` while `student_tab.loggedIn = "2300003"`.
4. **Restore `id` in MySQL BEFORE clicking Enroll:**
   ```sql
   UPDATE student_registration SET id = '2300003' WHERE id = '2300003_tmp';
   ```
5. Click **Enroll** (preview loads `U3` via `loggedIn`), then click **ENROLL**.
   - **Look for:** `⚠️ ACTUAL BUG (DF-DEF-05 + WB-DEF-03):` `UPDATE ... WHERE id='-'` affects 0 rows in DB, yet `"You have successfully enrolled"` still fires! Verify in MySQL (`SELECT id, enrolling_status, enroll_year, enroll_sem, last_edit FROM student_registration WHERE id = '2300003';`) that `enrolling_status` stayed `0` and `enroll_year` stayed `NULL`.
   - 📸 `[TAKE SCREENSHOT: B3_TCDF19a_enroll_id_dash_silent_fail.png]`
   - Click **Logout** to return to `logIn_frame`.

#### 2. `[TC-WB-18 / TC-DF-16]` (`U9` in `enroll`) & `[TC-DF-25(U9)]` (`U9` in `view_edit_info`)

1. Login as disposable user `2300100` (`R1` / `Test@1234`, created in Batch 2) and sit on `student_tab`.
2. Run in MySQL:
   ```sql
   USE student_reg;
   DELETE FROM student_registration WHERE id = '2300100';
   ```
3. Click **Enroll** (`[TC-WB-18 / TC-DF-16]`):
   - **Look for:** `rs.next()` is `false` → `"No record found!"` dialog; `enroll_year` / `enroll_sem` labels remain `"-"`. Click **Back**.
   - 📸 `[TAKE SCREENSHOT: B3_TCWB18_enroll_no_record_U9.png]`
4. Click **View My Profile** (`[TC-DF-25(U9)]`):
   - **Look for:** `"No record found!"` dialog; stale `"-"` propagates into `showTable()` SQL `WHERE year = '-' AND semester = '-'` (empty table).
   - 📸 `[TAKE SCREENSHOT: B3_TCDF25_U9_profile_no_record_stale_dash.png]`

---

## Master Screenshot Checklist (Deliverable 5)

| #   | Screenshot Filename                                | Test Case ID(s)                                         | Defect / Risk ID(s)                           |
| --- | -------------------------------------------------- | ------------------------------------------------------- | --------------------------------------------- |
| 1   | `B1_TC02_login_wrong_password.png`                 | `TC-02`                                                 | —                                             |
| 2   | `B1_TC03_login_no_match.png`                       | `TC-03`, `TC-WB-03`, `TC-DF-03`                         | —                                             |
| 3   | `B1_TC05_login_case_sensitivity_bug.png`           | `TC-05`                                                 | `R-02`                                        |
| 4   | `B1_TC06_non_student_role_error.png`               | `TC-06`, `TC-WB-02`, `TC-DF-02`                         | `R-04`                                        |
| 5   | `B1_TC01_login_success_welcome.png`                | `TC-01`, `TC-WB-01`, `TC-DF-01`                         | —                                             |
| 6   | `B1_TC19_student_menu_not_enrolled.png`            | `TC-19`, `TC-20`, `TC-DF-26`                            | —                                             |
| 7   | `B1_TC09_password_mismatch.png`                    | `TC-09`, `TC-WB-06`, `TC-DF-06`                         | —                                             |
| 8   | `B1_TC18_reset_incomplete_bug.png`                 | `TC-18`, `TC-WB-12`                                     | `R-06`, `WB-DEF-01`, `DF-DEF-03`              |
| 9   | `B1_TC10_empty_password_accepted_bug.png`          | `TC-10`                                                 | `R-05`                                        |
| 10  | `B1_TC11_all_empty_accepted_bug.png`               | `TC-11`                                                 | `R-05`                                        |
| 11  | `B1_TC13_invalid_email_accepted_bug.png`           | `TC-13`                                                 | `R-05`                                        |
| 12  | `B1_TC14_invalid_contact_accepted_bug.png`         | `TC-14`                                                 | `R-05`                                        |
| 13  | `B1_TC15_bva_length_L_plus_1_error.png`            | `TC-15`                                                 | `R-08`                                        |
| 14  | `B1_TC16_no_sex_selected_accepted_bug.png`         | `TC-16`, `TC-WB-10`, `TC-DF-09`                         | `R-05`, `WB-DEF-02`                           |
| 15  | `B1_TC17_invalid_year_sem_accepted_bug.png`        | `TC-17`                                                 | `R-05`                                        |
| 16  | `B1_TC21_profile_not_enrolled.png`                 | `TC-21`, `TC-WB-22`, `TC-DF-20`                         | —                                             |
| 17  | `B1_TC22_profile_enrolled_syllabus.png`            | `TC-22`, `TC-WB-23`, `TC-WB-26`, `TC-DF-20`             | —                                             |
| 18  | `B1_TCDF24_enroll_dead_arr_year_DFDEF01.png`       | `TC-DF-24`                                              | `DF-DEF-01`                                   |
| 19  | `B1_TCWB24_profile_status_undefined.png`           | `TC-WB-24`, `TC-DF-21`                                  | `DF-DEF-04`                                   |
| 20  | `B1_TC26_enroll_preview_Y1S1.png`                  | `TC-26`, `TC-WB-17`, `TC-DF-15`                         | —                                             |
| 21  | `B1_TC27_enroll_preview_Y2S2_to_Y3S1.png`          | `TC-27`, `TC-WB-19`, `TC-DF-17`                         | —                                             |
| 22  | `B1_TC28_enroll_preview_Y3S2_to_Summer.png`        | `TC-28`, `TC-WB-16`, `TC-DF-14`                         | —                                             |
| 23  | `B1_TC29_enroll_preview_Summer_to_Y4S1.png`        | `TC-29`, `TC-WB-13`, `TC-DF-12`                         | —                                             |
| 24  | `B1_TC30_enroll_preview_graduated.png`             | `TC-30`, `TC-WB-15`, `TC-DF-13`                         | —                                             |
| 25  | `B2_TC08_register_success_R1.png`                  | `TC-08`, `TC-WB-07`, `TC-WB-08`, `TC-DF-07`, `TC-DF-08` | `DF-DEF-02`, `DF-DEF-04`                      |
| 26  | `B2_TC12_duplicate_id_error.png`                   | `TC-12`, `TC-WB-11`, `TC-DF-10`                         | `DF-DEF-06`                                   |
| 27  | `B2_TCWB10_mysql_sex_female_fallback.png`          | `TC-16`, `TC-WB-10`, `TC-DF-09`                         | `WB-DEF-02`                                   |
| 28  | `B2_TCDF11_stale_reset_submit_bug.png`             | `TC-DF-11`                                              | `WB-DEF-01`, `DF-DEF-03`                      |
| 29  | `B2_TC34_register_sqli_error.png`                  | `TC-34`                                                 | `R-01`, `WB-DEF-07`                           |
| 30  | `B2_TC23_profile_update_silent_fail_bug.png`       | `TC-23`, `TC-WB-25`, `TC-DF-22`                         | `R-03`, `WB-DEF-04`, `WB-DEF-05`, `DF-DEF-07` |
| 31  | `B2_TC24_profile_empty_contact_silent_fail.png`    | `TC-24`                                                 | `R-09`, `WB-DEF-04`, `WB-DEF-05`              |
| 32  | `B2_TC25_profile_apostrophe_silent_fail.png`       | `TC-25`                                                 | `R-01`, `WB-DEF-04`, `WB-DEF-05`              |
| 33  | `B2_TC31_enroll_commit_success.png`                | `TC-31`, `TC-WB-20`, `TC-DF-18`                         | —                                             |
| 34  | `B2_TC32_double_enroll_bug.png`                    | `TC-32`                                                 | `R-07`                                        |
| 35  | `B2_TC30_graduated_enroll_bug.png`                 | `TC-30`                                                 | `R-07`                                        |
| 36  | `B2_TC33_login_sqli_bypass.png`                    | `TC-33`, `TC-WB-05`, `TC-DF-05`                         | `R-01`, `WB-DEF-07`                           |
| 37  | `B3_TCWB04_login_db_offline.png`                   | `TC-WB-04`, `TC-DF-04`                                  | `DF-DEF-06`                                   |
| 38  | `B3_TCDF23_profile_done_return_type_default.png`   | `TC-DF-23`                                              | `R-04`                                        |
| 39  | `B3_TCWB21_enroll_control_leakage_bug.png`         | `TC-WB-21`, `TC-DF-19(b)`                               | `WB-DEF-03`                                   |
| 40  | `B3_TCDF25_syllabus_missing_copy_paste_dialog.png` | `TC-DF-25`                                              | `WB-DEF-06`                                   |
| 41  | `B3_TCDF19a_enroll_id_dash_silent_fail.png`        | `TC-DF-19(a)`                                           | `DF-DEF-05`, `WB-DEF-03`                      |
| 42  | `B3_TCWB18_enroll_no_record_U9.png`                | `TC-WB-18`, `TC-DF-16`                                  | `DF-DEF-02`                                   |
| 43  | `B3_TCDF25_U9_profile_no_record_stale_dash.png`    | `TC-DF-25(U9)`                                          | `DF-DEF-07`                                   |
