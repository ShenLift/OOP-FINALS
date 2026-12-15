# OOP-FINALS
Code Ray Tracing

## GitHub Repository Guide

* **Repository:** `https://github.com/ShenLift/OOP-FINALS`
* **Purpose:** Refactored Java implementation of the **University Enrollment & Billing System** for ITMC212 Object-Oriented Programming.

### Branch Structure
* `main` — Default branch (`origin/HEAD`).
* `jas` — Active working branch containing the interface-segregated refactoring of `UniversityLegacySystem.java`.
* `Maddy`, `jow` — Additional team member branches.

**How to switch branches on GitHub:**
1. Open the repository page on GitHub.
2. Click the branch dropdown in the top-left (above the file list).
3. Select the branch you want to inspect (e.g., `jas`).

### File Structure (on branch `jas`)
* `README.md` — Repository overview and navigation guide.
* `UniversityLegacySystem.java` — Main source file, organized into three sections:
  1. **Segregated Interfaces (Lines 5–48):** `UniversityEntity`, `Enrollable`, `Auditable`, `Billable`, `Discountable`, `ResearchGrantEligible`, `Salaried`.
  2. **Entity Classes (Lines 52–536):** `RegularUndergrad`, `GraduateStudent`, `InternationalExchangeStudent`, `TeachingAssistant`, `ExternalAuditor`.
  3. **Controller / Entry Point (Lines 538–737):** `UniversityLegacySystem` (`main()` menu loop and `selectEntity()`).
* `*.class` — Pre-compiled Java bytecode files (`UniversityEntity.class`, `Billable.class`, `RegularUndergrad.class`, etc., plus `UniversityEntityOperations.class` from the earlier version).

### How to Navigate & Run Locally
1. **Clone the repository and switch to the working branch:**
   ```bash
   git clone https://github.com/ShenLift/OOP-FINALS.git
   cd OOP-FINALS
   git checkout jas
   ```
2. **Inspect the code:** Open `UniversityLegacySystem.java`—start at the top for the 7 capability interfaces, scroll down for the 5 entity classes, and check `main()` at the bottom for the menu controller.
3. **Compile and run:**
   *(Note: remove the stray `w` after the final `}` on line 737 of `UniversityLegacySystem.java` before compiling.)*
   ```bash
   javac UniversityLegacySystem.java
   java UniversityLegacySystem
   ```
