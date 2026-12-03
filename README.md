# Student Portal - Selenium Tests (Java + TestNG + Maven)

25 automated test cases, Page Object Model, HTML reports with screenshots on failure.

## Prerequisites
- JDK 17+, Maven 3.8+, Google Chrome
- Student Portal website running at http://localhost:3000 (MongoDB must be running too)

## Run
    mvn clean test                    (headless: no Chrome window opens, default)
    mvn clean test -Dheadless=false   (show the Chrome window while tests run)
    mvn test -Dtest=LoginTest         (only one class)

## Reports (created in the `reports` folder after every run)
| File | What it shows |
|------|---------------|
| `reports/Automation-Summary.html` | Total vs executed, passed / failed / skipped, pass %, results by test type, per-test table |
| `reports/Extent-Report.html` | Detailed ExtentReports dashboard, categories, stack traces, failure screenshots |

The same summary is printed in the console at the end of the run.

## Test cases
| ID | Module | Type | Scenario | Expected result |
|----|--------|------|----------|-----------------|
| TC01 | Login | UI | Login page loads | Title "Student Login", form visible |
| TC02 | Login | Positive | Valid username + password | "Login Successful", opens dashboard |
| TC03 | Login | Positive | Login using email | "Login Successful", opens dashboard |
| TC04 | Login | Negative | Both fields empty | "Please enter username and password" |
| TC05 | Login | Negative | Password empty | "Please enter username and password" |
| TC06 | Login | Negative | Username empty | "Please enter username and password" |
| TC07 | Login | Negative | Wrong password | "Invalid username or password" |
| TC08 | Login | Negative | Unknown user | "Invalid username or password" |
| TC09 | Login | Security | SQL-injection style input | Rejected, stays on login page |
| TC10 | Login | Security | Open dashboard without login | Redirected to login page |
| TC11 | Register | UI | Register page loads | Title "Student Registration" |
| TC12 | Register | Positive | Valid registration, then login | "Registration successful", new user can log in |
| TC13 | Register | Negative | All fields empty | "All fields are required" |
| TC14 | Register | Negative | Invalid email | "Invalid email address" |
| TC15 | Register | Boundary | Password length 4 (min - 1) | "Password must be at least 5 characters" |
| TC16 | Register | Boundary | Password length 5 (min) | "Registration successful" |
| TC17 | Register | Negative | Existing username | "Username or email already exists" |
| TC18 | Register | Negative | Existing email | "Username or email already exists" |
| TC19 | Register | UI | Login link | Opens login page |
| TC20 | Dashboard | Positive | Welcome text and profile | "Welcome, Demo Student", email and username shown |
| TC21 | Dashboard | Positive | Course list | 4 courses listed |
| TC22 | Dashboard | Positive | Enroll in course | "Enrolled successfully", button becomes Drop |
| TC23 | Dashboard | Positive | Drop course | "Course dropped", button becomes Enroll |
| TC24 | Dashboard | Positive | Logout | Back on login page, token cleared |
| TC25 | Dashboard | Security | Open dashboard after logout | Redirected to login page |

Totals: Positive 8, Negative 9, Boundary 2, Security 3, UI 3 = 25.

## Notes
- Registration tests create new users with timestamp names, so they can be re-run any time.
- Do not change the demo account (`student` / `12345`, "Demo Student", `student@example.com`); several tests rely on it.

## Project structure
    src/test/java/com/student/
      base/BaseTest.java            browser setup / teardown
      pages/                        LoginPage, RegisterPage, DashboardPage (locators + actions)
      tests/                        LoginTest, RegisterTest, DashboardTest
      listeners/TestListener.java   builds the HTML reports and summary
