# Review and correction notes

## Corrections made

- Fixed the customer loan application form contract: it now submits `action=apply` and a selected active `accountId`, which the servlet/service require.
- Added the missing EMI calculator form with `action=emi`.
- Fixed beneficiary add/delete form actions and corrected JSP property names to match the `Beneficiary` model. Added saved-beneficiary selection to the transfer form.
- Fixed the admin transaction search field (`keyword`) to match `AdminTransactionServlet`.
- Corrected transaction, loan, beneficiary and transaction-limit JSP properties to match their Java model getters.
- Corrected customer/admin dashboard EL keys to match the maps returned by `DashboardService`.
- Corrected the closure-request identifier in the admin page and exposed approve/reject actions for pending account and closure requests.
- Added the missing `css/error.css` referenced by all three error pages.
- Removed the hard-coded database password from `db.properties`. Database settings can now be supplied through `BANK_DB_URL`, `BANK_DB_USERNAME`, `BANK_DB_PASSWORD` or equivalent JVM properties.
- Updated the SQL script warning: it drops and recreates project tables and therefore deletes existing project data when rerun.
- Removed generated `target/` build output and local IntelliJ workspace state from the deliverable.

## Static checks completed

- Parsed `pom.xml` and `WEB-INF/web.xml` as XML.
- Checked servlet paths used by JSP forms and links against the servlet annotations.
- Checked authenticated POST forms for CSRF hidden fields.
- Checked referenced CSS/JavaScript assets exist.
- Checked the updated `DBConnection.java` compiles with the available JDK 21 compiler.
- Checked `app.js` syntax with Node.js.
- Verified the BCrypt hashes in `database.sql` match the documented sample admin password, customer password and transaction PIN.

## Checks not performed

A full Maven build, JSP compilation, Tomcat deployment, and live MySQL workflow test were not run in this environment: Maven, Tomcat and MySQL server/client are not installed here. Therefore the final source is statically reviewed, but it is not represented as runtime-tested. Run `mvn clean package` and test the workflows locally using the setup steps in `README.md`.

## Known educational-demo limitations

- Forgot-password displays the reset link on-screen because no email service is configured.
- Loan approval changes the application status; it does not automatically disburse/credit the loan amount to an account.
- The supplied SQL is sample/demo data and is not suitable for a production banking environment.


## Final handoff update (2026-12-08)

- Replaced the project SQL file with the user's newly supplied original `bank.sql` schema and sample data.
- Corrected the misleading rerun wording in the supplied SQL header: the script drops and recreates tables, so rerunning it deletes existing table data.
- Added explicit MySQL Workbench import/verification steps, IntelliJ IDEA setup, Tomcat 10.1 deployment details, context path, URLs, credentials and troubleshooting to `README.md`.
- Clarified the supported JDK baseline as Java 17 or newer; the Maven compiler release remains 17.
- Removed local IntelliJ `.idea` and `.iml` workspace metadata from the handoff ZIP.

## Final environment checks

Executed successfully:
- Parsed `pom.xml` and `WEB-INF/web.xml` as XML.
- Ran `node --check` on `src/main/webapp/js/app.js`.
- Scanned the SQL file and found all 11 expected table definitions.
- Checked JSP references to local CSS/JS assets; all 8 discovered references resolve.
- Compared the executable SQL token stream against the SQL already present in the project; schema and seed statements match.

Not executed (tools/services unavailable in this environment):
- `mvn clean compile` / `mvn clean package`: Maven is not installed.
- Tomcat deployment/JSP compilation: Tomcat is not installed.
- Live MySQL import and banking workflow tests: MySQL Server/client is not installed.

The source has therefore received static checks, but no successful Maven build, Tomcat deployment, or live database test is claimed. Please run `mvn clean package` and perform the local MySQL/Tomcat smoke test using `README.md` before submission.


## UI/UX redesign (frontend only)

Scope: CSS, JavaScript, JSP/JSPF markup and one web.xml addition. No Java, pom.xml or SQL file was changed.

Root causes found and fixed
- `style.css` imported Google Fonts, but `SecurityHeadersFilter` only allows same-origin assets, so the intended fonts never loaded. Now a system font stack is used.
- `web.xml` had no `<jsp-config>` for `*.jspf`. Tomcat only compiles `*.jsp`/`*.jspx` by default, so the layout fragments could be served as raw text. A property group now compiles them (UTF-8).
- `<c:set var="pageTitle">` used page scope but is read inside an included fragment, so browser tab titles were blank. It now uses `scope="request"`.
- Shortcut links and sidebar icons were Unicode glyphs (render differently per OS). They are now an inline SVG sprite (`common/icons.jspf`).
- Inputs inside tables (admin decision forms) were unstyled because input styles only applied inside `.field`. Controls are now styled globally.
- Customer name was printed without escaping in the header and welcome banner; it now uses `<c:out>`.
- Page content had no UTF-8 `pageEncoding` directive, risking garbled `₹` and `·`. Added to every page.

Design system: single `css/style.css` with tokens in `:root`, no duplicate selectors, no CSS appended as overrides. `css/error.css` now builds on it.

Verification actually performed
- All 27 original forms compared with the new JSPs: actions, methods, field names, hidden inputs, CSRF fields and required flags are identical.
- Java sources, pom.xml and database.sql are byte-identical to the previous version.
- JSTL tags balanced, includes resolve, files are UTF-8 without BOM, web.xml parses.
- Pages were rendered with sample data in headless Chromium at 1440, 1100, 820 and 390 px: no horizontal overflow, no icon/text overlap, no console errors. This used a simplified local renderer, not Tomcat.

NOT verified here (no Maven, Tomcat, MySQL or network in this environment)
- `mvn clean package`, JSP compilation by Jasper, and a live Tomcat 10.1 deployment. Run them locally; see README.md.
