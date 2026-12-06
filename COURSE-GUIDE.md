# Course guide and code index

## Updated OOP demonstration

1. Register one student and one teacher. Open **Settings → Java course demonstration**. The same Person reference calls displayInfo() and getRole() on each directory entry. Java selects the override for the actual profile. The student row includes its class ID. The existing role() accessor forwards to getRole().
2. Open Students or Teachers and choose Search. For S12 or T12 enter 12 in the corresponding directory. Searchable.searchById(int) tests a single profile. Full IDs and partial names also work.
3. The demo calls makePayment(2.50) through Payable and prints the remaining 7.50 balance. FeePayment implements both Payable and Serializable. Its immutable payment operation returns a new receipt. The real fees menu uses the decimal overload to preserve the amount typed. Older receipts still contribute to payment history and the live balance. Only new receipts store a balance snapshot.

## Point to the implementation

| Week | Course topic | Code to show |
|---|---|---|
| 1 | OOP and the Java platform | SchoolWeb.main is the entry point. javac in the JDK produces class files. The JVM executes them with the Java runtime libraries. Student, Teacher and Admin reuse Person's identity and authentication behavior. |
| 2 | Types, variables, casts, operators, expressions, conditions, loops and input/output | SchoolWeb reads browser form submissions. Portal.apply dispatches actions using switch. SchoolManagementSystem.marksheet loops over subjects, totals integer marks and casts to double for averages. ReportDesk.take uses while. |
| 3 | Classes, objects, methods, visibility and UML | Compare new Student in addStudent with the class relationships below. Person fields are private, its constructor protected, id public and the service's login method package-access. |
| 4 | Encapsulation, constructors and this | Person.rename validates a private field. Credential hides the verifier. CourseDemo has no-argument, parameterized and copy constructors with this(...) chaining. |
| 5 | Static vs instance, object arrays, references and parameter passing | CourseDemo.TITLE has a static initializer. Each CourseDemo has its own text. revise receives a copy of an object reference. The demo shows the result of mutation and local reassignment. directory returns a Person array. |
| 6 | Inheritance, overloading and overriding | Student extends Person. The two register methods accept Student or Teacher. Each role overrides getRole() and displayInfo(). |
| 7 | Constructor chaining, Object and runtime polymorphism | The role constructors call super. Person overrides Object.toString. The course demo iterates over Person[] and calls getRole() and displayInfo() on mixed concrete types. |
| 8 | Abstraction, interfaces and multiple inheritance of type | Person provides shared state and abstract getRole() and displayInfo() methods. Named and Identified define independent contracts. Person implements both. |
| 9 | Exception hierarchy, checked/unchecked exceptions, try/catch/finally and throw/throws | Inspect Credential, login, student, mark, money and pay. SchoolWeb handles validation errors and returns feedback to the browser. Its finally blocks clear password arrays. |
| 10 | Byte and character I/O, buffering, serialization, threads | save/load use buffered object streams. CourseDemo.show writes UTF-8 text. ReportDesk.preview runs a Runnable FutureTask on a Thread and prints NEW and TERMINATED states. |
| 11 | Synchronization, race conditions, wait/notify and networking | ReportDesk.submit uses a synchronized block. take uses a synchronized method and waits while the pending request is empty. Both use the same monitor. ServerSocket accepts a loopback TCP connection and data streams transfer a length-prefixed UTF-8 report. |
| 12 | Architecture, patterns and case study | SchoolWeb routes requests to Portal. SchoolManagementSystem owns the ArrayList records and school rules. ReportDesk demonstrates a one-producer, one-consumer handoff. Show the complete exam-to-marksheet workflow as the case study. |

The general outline also mentions destructors and object pointers. Java handles object memory through garbage collection and exposes object references. The project uses try-with-resources to release files and sockets deterministically.

## Class relationships

```mermaid
classDiagram
    Named <|.. Person
    Identified <|.. Person
    Person <|-- Admin
    Person <|-- Teacher
    Person <|-- Student
    Person *-- Credential
    SchoolWeb --> SchoolManagementSystem
    SchoolManagementSystem o-- SchoolClass
    SchoolManagementSystem o-- Person
    SchoolClass "1" <-- "*" Student
    SchoolClass "1" <-- "*" Subject
    Teacher "0..1" <-- "*" Subject
    Student "1" <-- "*" Attendance
    Student "1" <-- "*" Result
    Exam "1" <-- "*" Result
    Subject "1" <-- "*" Result
    Student "1" <-- "*" FeePayment
    Student "1" <-- "*" Tuition
    Subject "1" <-- "*" Timetable
```

## Class and method guide

| File | Purpose and methods |
|---|---|
| SchoolWeb and Portal | SchoolWeb starts the HTTP server and authenticates requests. Portal dispatches actions and enforces role permissions. |
| Person | Constructor establishes stable ID, name and credential. id and name are accessors. rename validates changes. accepts verifies a password. getRole and displayInfo define the abstract contract and toString formats a profile row. |
| Admin, Teacher, Student | Each constructor calls the parent constructor. Each role method returns its own display role. Student also stores and exposes classId. |
| Named, Identified | name and id are interface methods for display name and stable identity. |
| Credential | Constructor enforces minimum length, creates a salt and hashes the password. hash derives bytes with PBKDF2. matches compares verifiers. |
| SchoolClass, Attendance, Result, FeePayment, Timetable, Tuition | Immutable record classes representing a group, a dated status, one subject mark, a payment, a weekly lesson and a tuition bill. Their constructors capture their named fields. Each component has an accessor of the same name. |
| Exam | Stores an exam ID, title, class and snapshot of subject IDs. Its constructor and subjectIds accessor copy the list to protect the snapshot. |
| Subject | Constructor sets identity and class. id, title, classId and teacherId expose the catalog fields. assign updates the teacher link. |
| SchoolManagementSystem | Constructor validates the initial username. next generates persistent unique IDs. directory supplies polymorphic profiles. login verifies credentials. register overloads insert typed profiles. addStudent and addTeacher construct accounts. student, teacher, group, subject and exam resolve IDs. search lists or matches people. deleteStudent and deleteTeacher remove dependent records. addClass and addSubject validate catalog additions. assign links a teacher and subject. teaches checks class assignment. |
| SchoolManagementSystem, academic and financial methods | markAttendance inserts or corrects a dated record. history lists dates and counts attendance. createExam freezes the subject list. mark validates and records one score. grade and points implement the grading scale. marksheet produces the total, grade and GPA when complete. money validates precision and sign. billed and paid calculate amounts. setFee updates tuition, pay appends a payment, and statement calculates the balance. schedule checks lesson times and conflicts. save and load write and restore the school. |
| Four custom exception classes | StudentNotFoundException, InvalidMarksException, InvalidFeeException and InvalidPasswordException carry specific error messages through their constructors. The menu catches them and allows another attempt. |
| CourseDemo | Overloaded constructors initialize or copy demo text. revise demonstrates mutation and reference reassignment. show runs the demonstrations and exports the directory. |
| ReportDesk | submit places a snapshot and notifies the worker. take waits for and consumes the snapshot. preview starts and joins the server thread and transfers the report over TCP. |
