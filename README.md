# School Management System Using Java

A local school ERP with a browser portal. The final version is in **src/**. Run one instance at a time. It uses Java 17, ArrayList and local files. All dependencies are part of the JDK.

## Authors

- [Tahsin Ayon (@AyonSensei)](https://github.com/AyonSensei)
- [@252-15-725-wq](https://github.com/252-15-725-wq)

## Local storage

The web and password-reset launchers share data/school.dat. Password-reset .bak files are created in the same data folder. On first use the folder is created automatically. An existing school.dat from the old project root is moved into it if there is no current data file.

## Run the web portal

Use JDK 17 or newer. Extract the project, then double-click **run-web.bat**. Keep the server window open. Sign in at http://127.0.0.1:8080/ with the existing admin username or a student or teacher username (existing teachers may use their prior login). A fresh folder prompts for first-time administrator setup. Use one running instance per data file, including the reset utility. Stop the server with Ctrl+C before running another version.

The installed project uses its existing school.dat. The distributable contains source code and no personal records. If moving your own records, close the running app, back up school.dat, and copy it into the new project’s data folder before starting. Keep JavaScript enabled for the browser interface.

## Redesign

The desktop sidebar collapses. On smaller screens the menu button opens navigation. Ctrl+K opens workspace search. The bell lists upcoming lessons and dated exams for the signed-in role. Use Settings to view account details or, as an administrator, edit the school name. Settings also links to the original OOP demonstration.

Attendance percentages use marked students as the denominator. The chart shows daily counts for the last seven days. Enrollment counts are grouped by class. Recent activity uses dated attendance and payment entries. Calendar items come from scheduled lessons and optional examination dates. Older exams remain unscheduled until a date exists. Teacher profiles support editable contact details. Reports open the appropriate live register, marksheets or fee ledger.

The existing class names and serialization identifiers are retained for compatibility with saved records. New fields on older records default to empty. SchoolWeb handles HTTP, Portal dispatches actions, PortalData scopes read models to the signed-in user, and web.Views loads templates and static resources. The school service remains responsible for validations and grade/fee calculations. Presentation is in web/templates and web/static. No external fonts, icon requests or package installation are needed. Sidebar symbols use Windows Segoe MDL2 Assets. See PROJECT-TREE.txt for the complete source layout.

## Local admin password recovery

Close the server, open reset-admin.bat, enter the new password twice in the local recovery window, then relaunch run-web.bat.

## Classroom walkthrough

Use Class & section to add a class. Add subjects and assign teachers under Subject management. Register a student, mark attendance and enter examination results. Open Settings and select the Java course demonstration to show the OOP concepts.

## Project decisions

- The grade scale is A+ (80–100, 5 points), A (70–79, 4), A- (60–69, 3.5), B (50–59, 3), C (40–49, 2), D (33–39, 1), F (0–32, 0). Overall grade uses the unrounded mean mark. GPA averages the individual subject points. Each subject has equal weight.
- An exam takes a snapshot of its class subjects. Missing marks stay pending. A real zero counts as a mark. Entering a mark again updates it.
- Tuition is a single bill per student. Money supports up to two decimal places. Payments must be positive, and payments above the balance are rejected.
- A student profile update changes the name. Class membership stays fixed so earlier examinations and attendance keep their original context. Deleting a student also deletes their attendance, marks, tuition and payments. Deleting a teacher clears their assignments and routine slots. The menu asks for DELETE before deleting a profile.
- Data is saved in data/school.dat using buffered Java serialization. Use the data file created by your own copy. The class demo exports directory-report.txt using a buffered character stream.

## Student and teacher account access

Register students with a name and class, and teachers with their name. Give each person their school ID and one-time code privately. Choose Activate or recover student / teacher account on the login page, enter the ID and code, then choose a unique username and password. The school record determines the role. Codes work once for up to 24 hours. Reissuing replaces the previous code. Existing teachers retain their prior login.

Students and teachers can change their username in Settings with their current password. Administrators issue recovery codes in the profile dialog. Successful recovery signs out earlier sessions for that account.
