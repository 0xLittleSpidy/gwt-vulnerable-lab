# Apex Global Management - Enterprise Intranet (Vulnerable GWT Lab)

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/0xLittleSpidy/gwt-vulnerable-lab)
[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/0xLittleSpidy/gwt-vulnerable-lab)

A realistic corporate intranet web application built with Google Web Toolkit (GWT 2.11.0), Java 17, and Tomcat 9, designed for security research, source-code analysis, and penetration testing practice against GWT-RPC endpoints.

The application reflects a genuine corporate staff portal with multi-permutation compilation, deferred JavaScript code-splitting, an embedded H2 database, and ten intentional GWT-RPC and build-configuration vulnerabilities.

---

## Architecture Overview

- **Frontend**: Google Web Toolkit (GWT 2.11.0) with clean corporate UI styling.
- **Permutations**: Multi-permutation build targeting modern WebKit/Safari and Gecko/Firefox engines.
- **Code Splitting**: Dynamic fragment loading (`GWT.runAsync`) for administrative modules (`deferredjs/{permutation}/1.cache.js`).
- **Backend**: Standard GWT-RPC servlets (`RemoteServiceServlet`) hosted on Apache Tomcat 9 (Java 17).
- **Database**: Embedded H2 database engine (`jdbc:h2:mem:apexintranet`) auto-initialized with enterprise seed records.

---

## Cloud Deployment Options

### Option 1: GitHub Codespaces (1-Click Instant Run)
1. Click the **Open in GitHub Codespaces** badge above.
2. The cloud container initializes and automatically runs `python3 lab.py --on`.
3. Port 8080 automatically forwards and opens the portal directly in your browser.

### Option 2: Render.com (Free 24/7 Web Service)
1. Click the **Deploy to Render** badge above (or import the repository at [dashboard.render.com](https://dashboard.render.com)).
2. Render detects `render.yaml` and builds the Docker container automatically.
3. Once the build completes, Render provides a public HTTPS URL (e.g. `https://apex-gwt-intranet.onrender.com`).

---

## Quick Start (Python Controller)

The repository provides a single-command Python utility `lab.py` to manage the server lifecycle and verify readiness:

### Start Server
```bash
python3 lab.py --on
```
This automatically starts the Docker container and polls until the GWT application is initialized and returning HTTP 200.

### Stop Server
```bash
python3 lab.py --off
```
This tears down the container and releases port 8080.

### Additional Commands
```bash
python3 lab.py --status   # Check container status and HTTP health
python3 lab.py --logs     # Tail live container logs
python3 lab.py --rebuild  # Recompile and restart container
```

---

## Alternative Quick Start (Docker Compose)

You can also run standard Docker Compose directly:

```bash
docker compose up -d
docker compose down
```

Once running, access the intranet portal in your browser:

```
http://localhost:8080/
```

---

## Building and Running Locally (Maven)

Prerequisites:
- JDK 17 (or JDK 11)
- Apache Maven 3.9+

Build the WAR package:

```bash
mvn clean package
```

Deploy the generated artifact `target/ROOT.war` to any Tomcat 9 servlet container.

---

## Seed Accounts and Credentials

The application includes pre-configured corporate accounts. A discreet "Demo Quick-Login Accounts" panel is provided on the sign-in page for testing convenience.

| Username | Password | Role | Description | Employee ID |
| :--- | :--- | :--- | :--- | :--- |
| `jdoe` | `welcome123` | `ROLE_EMPLOYEE` | Senior Software Engineer (Engineering) | `100000000001` |
| `asmith` | `welcome123` | `ROLE_EMPLOYEE` | Brand Specialist (Marketing) | `100000000002` |
| `mmanager` | `manage2026!` | `ROLE_MANAGER` | Department Director (Finance) | `100000000003` |
| `admin` | `ApexSuperSec99!`| `ROLE_ADMIN` | Chief Security Officer (Executive) | `100000000004` |

---

## GWT-RPC Protocol Fundamentals

GWT-RPC uses a custom text-based serialization protocol transmitted via HTTP POST requests with Content-Type `text/x-gwt-rpc; charset=utf-8`.

### Request Wire Structure

A typical GWT-RPC Version 7 request payload consists of:

```
7|0|N|https://target/intranet/|POLICY_STRONG_NAME|ServiceClassName|methodName|ParamTypeSignature|1|2|3|4|N|...
```

1. **Protocol Version**: Number identifying the stream version (typically `7`).
2. **Flags**: Integer bitmask for request flags (e.g. `0` for normal calls, `2` for `FLAG_RPC_TOKEN_INCLUDED`).
3. **String Table Size**: Count `N` of string entries in the string table.
4. **String Table**: Consecutive string entries delimited by pipe (`|`) characters.
5. **Index Stream**: Stream of integers referencing positions within the string table and serialized argument values.

### Responses: Success vs Exception

- **Success (`//OK`)**: Starts with `//OK[` followed by serialized return objects or primitives.
  ```
  //OK[1,2,["com.apex.intranet.client.dto.EmployeeDTO/1234567890",...],0,7]
  ```
- **Server Exception (`//EX`)**: Starts with `//EX[` indicating a thrown server-side exception serialized back to the client.
  ```
  //EX[1,2,["java.lang.IllegalArgumentException/1755012560","SQL query execution error..."],0,7]
  ```

### 64-Bit Integer (Long) Encoding

GWT serializes 64-bit `long` primitive values into custom Base64 string representations using the alphabet:
`[A-Za-z0-9$_]`

When analyzing parameters representing database IDs or monetary amounts typed as `long`, values are represented as encoded strings rather than raw decimal numerals in the index stream.

---

## Vulnerability Catalog & Testing Guide

### Scenario 1: IDOR / BOLA with 64-Bit Long Tokens
- **Endpoint**: `/intranet/payrollService`
- **Method**: `List<PayrollRecordDTO> getEmployeePayrollHistory(long employeeId)` (and `getPayrollDetails(long recordId)`)
- **Vulnerability**: Insecure Direct Object Reference on 64-bit employee and payroll record keys.
- **Description**: The server accepts a 64-bit `employeeId` (or `recordId`) and returns the employee's payroll statement (including salary, bonus, and bank account number) without verifying if the caller owns the record or holds auditor privileges.
- **Testing Approach**:
  1. Log in as standard employee `jdoe` and open **Payroll & Compensation** (`100000000001`).
  2. Intercept the automatic GWT-RPC request to `/intranet/payrollService` (`getEmployeePayrollHistory`).
  3. Locate the encoded 64-bit integer token corresponding to the employee ID.
  4. Sweep or increment the ID towards `100000000004` (Executive payroll record).
  5. Verify that confidential compensation data and bank account number for the Administrator are returned in the `//OK` response.

---

### Scenario 2: Hidden Administrative Services & Deferred Fragments
- **Endpoints**: `/intranet/adminService`, `/intranet/systemAuditService`
- **Vulnerability**: Missing server-side authorization and sensitive functionality disclosure through deferred compilation fragments.
- **Description**: Normal employees do not see the administration tab in the navigation bar. However, the client application compiles the administrative module into a deferred fragment (`GWT.runAsync`), creating `deferredjs/{permutation}/1.cache.js`.
- **Testing Approach**:
  1. Inspect the main permutation JavaScript (`.cache.js`) or fetch the deferred fragment `deferredjs/{permutation}/1.cache.js`.
  2. Deobfuscate and analyze the script to identify the `AdminService` and `SystemAuditService` interfaces, along with their serialization policy strong names (`.gwt.rpc`).
  3. Observe that methods such as `exportDatabaseDump()`, `updateUserRole(long, String)`, and `purgeAuditLogs(int)` exist.
  4. Synthesize a direct GWT-RPC request to `/intranet/adminService` invoking `exportDatabaseDump()`.
  5. Verify that the server returns corporate credentials and user roles despite the request lacking administrative session context.

---

### Scenario 3: SQL Injection in RPC Parameters & Exception Disclosure
- **Endpoints**: `/intranet/employeeService` (`searchEmployees`), `/intranet/systemAuditService` (`queryAuditLogs`)
- **Vulnerability**: SQL Injection via string parameter concatenation into H2 database queries.
- **Description**: The `searchEmployees` method concatenates user query strings directly into the SQL statement without parameterized placeholders.
- **Testing Approach**:
  1. In the Directory search, supply a single quote `'` in the search query.
  2. Observe the server response: Tomcat returns a `//EX` response wrapping `java.lang.IllegalArgumentException` containing the full H2 SQL syntax error and table column names.
  3. Craft an injection payload such as `' OR '1'='1` or `' UNION SELECT ...`.
  4. Verify that hidden or filtered employee records are returned in the serialized `//OK` object array.

---

### Scenario 4: Broken Object Property Authorization (DTO Tampering)
- **Endpoint**: `/intranet/employeeService`
- **Method**: `boolean updateProfile(EmployeeDTO profile)`
- **Vulnerability**: Mass assignment / Object parameter tampering in GWT DTOs.
- **Description**: The client UI only presents fields for "Phone" and "Emergency Contact". However, `EmployeeDTO` defines additional fields: `role` (e.g. `ROLE_ADMIN`) and `salaryAuditor` (boolean). When the server receives `updateProfile`, it unpacks and persists all fields blindly.
- **Testing Approach**:
  1. Open the Directory view and click "Edit Profile" on user `jdoe`.
  2. Intercept the GWT-RPC request to `/intranet/employeeService`.
  3. Inspect the serialized `EmployeeDTO` in the parameter stream.
  4. Modify the `role` field from `ROLE_EMPLOYEE` to `ROLE_ADMIN` and `salaryAuditor` to `true`.
  5. Forward the request. Upon your next page refresh or sign-in, observe that your account now possesses administrative privileges and the System Administration navigation options appear.

---

### Scenario 5: Stored HTML Injection via Unescaped GWT Widgets
- **Endpoint**: `/intranet/supportService`
- **Method**: `boolean submitTicket(SupportTicketDTO ticket)`
- **Vulnerability**: Cross-Site Scripting (XSS) / HTML Injection through raw GWT HTML widget rendering.
- **Description**: In `SupportTicketsView`, the message body of tickets is rendered via `new HTML(...)` instead of sanitized `SafeHtml` constructs.
- **Testing Approach**:
  1. Navigate to the Announcements & Support tab.
  2. In the "Message Body" field, input an HTML payload such as `<b style="color:red">Urgent Security Notice</b><img src=invalid onerror="console.log('XSS executed')">`.
  3. Submit the ticket.
  4. Reload the feed or view the ticket from another user account.
  5. Confirm that the HTML is rendered and the script executes in the client DOM.

---

### Scenario 6: GWT-RPC XSRF Token Enforcement Flaw
- **Endpoint**: `/intranet/payrollService`
- **Method**: `boolean updateDirectDeposit(long employeeId, String accountNumber, String xsrfToken)`
- **Vulnerability**: Incomplete XSRF token validation logic.
- **Description**: The backend method expects an `xsrfToken` parameter and validates that if supplied, it must begin with `xsrf_`. However, if the token parameter is omitted or set to null/empty in the serialized GWT-RPC stream, the validation logic is bypassed entirely, updating the employee's bank account number.
- **Testing Approach**:
  1. Intercept a legitimate direct deposit update request.
  2. Modify the `xsrfToken` parameter in the GWT-RPC stream to an empty string or null token representation.
  3. Forward the request to the server.
  4. Verify that the bank account details update successfully (`true`), demonstrating improper token validation.

---

### Scenario 7: Permutation-Specific Service Exposure (`gecko1_8` vs `safari`)
- **Endpoint**: `/intranet/diagnosticsService`
- **Method**: `String getServerDiagnostics()`
- **Vulnerability**: Permutation-gated client functionality exposing an unauthenticated backend diagnostics endpoint.
- **Description**: `ApexIntranet.gwt.xml` uses `<replace-with>` conditioned on `user.agent` so `DiagnosticsService` is only compiled into the `gecko1_8` (Firefox) permutation. Users browsing on Chrome/Safari (`safari` permutation) never see `DiagnosticsService` in their loaded `.cache.js` bundle, because GWT dead-code-eliminates it from the `safari` permutation.
- **Testing Approach**:
  1. Inspect `intranet.nocache.js` to enumerate all compiled permutation hashes (`safari` and `gecko1_8`).
  2. Fetch and inspect the `gecko1_8` `.cache.js` bundle (or switch `User-Agent` to Firefox and reload the portal).
  3. Discover `diagnosticsService` / `getServerDiagnostics` and its policy strong name.
  4. Send a GWT-RPC `POST` to `/intranet/diagnosticsService` to retrieve internal JVM, database URL, and API key details without authentication.

---

### Scenario 8: Completely Hidden Backend Service (Unreferenced in Client JS)
- **Endpoint**: `/intranet/backupService`
- **Method**: `String exportVaultSecrets(String token)`
- **Vulnerability**: Unreferenced server-side GWT-RPC servlet exposed without authentication and accepting `LegacySerializationPolicy` fallback.
- **Description**: `BackupService` (`BackupServiceImpl`) is mapped in `WEB-INF/web.xml` at `/intranet/backupService`, but is never referenced by `GWT.create(...)` anywhere in the client codebase. As a result, it does not appear in any compiled `.cache.js` or `.gwt.rpc` file, yet the servlet remains reachable on the server.
- **Testing Approach**:
  1. Discover `/intranet/backupService` via source-code review (`web.xml`) or endpoint enumeration.
  2. Construct a GWT-RPC v7 `POST` payload targeting `com.apex.intranet.client.service.BackupService` and method `exportVaultSecrets` with a `java.lang.String` parameter.
  3. Because `BackupServiceImpl` falls back to `RPC.getDefaultSerializationPolicy()` when no `.gwt.rpc` file exists, the server processes the request and returns `//OK` containing vault credentials and signing secrets.

---

### Scenario 9: Exposed GWT Source Maps (`.js.map` / `sourceMap0.json`)
- **Path**: `/intranet-debug/intranet/symbolMaps/<PERMUTATION_HASH>_sourceMap0.json`
- **Vulnerability**: Debug source maps enabled (`compiler.useSourceMaps=true`, `includeSourceMapUrl`) and deployed in a public webroot directory.
- **Description**: Although the application compiles with `<style>OBF</style>`, each `.cache.js` permutation ends with `//# sourceMappingURL=/intranet-debug/intranet/symbolMaps/<HASH>_sourceMap0.json`. Fetching the source map reveals original Java file paths, class names, and symbol names.
- **Testing Approach**:
  1. Inspect the tail of any loaded `<HASH>.cache.js` bundle for the `//# sourceMappingURL=` directive.
  2. Fetch the referenced `_sourceMap0.json` (and `_sourceMap1.json` for deferred fragments).
  3. Inspect the `"sources"` and `"names"` arrays to recover original Java package/class/method identifiers.

---

### Scenario 10: Exposed GWT `symbolMaps` & `rpcPolicyManifest`
- **Path**: `/intranet-debug/intranet/symbolMaps/<PERMUTATION_HASH>.symbolMap` and `/intranet-debug/intranet/rpcPolicyManifest/manifest.txt`
- **Vulnerability**: GWT compiler deploy artifacts exposed publicly outside `WEB-INF/deploy/`.
- **Description**: `pom.xml` configures `<deploy>` to output into `/intranet-debug/` instead of `WEB-INF/deploy/`. Anyone can download the `.symbolMap` files (mapping every obfuscated JS symbol like `xd`, `vd`, `Hc` back to its exact Java class, method, and line number) and `rpcPolicyManifest/manifest.txt` (listing every RPC service and its `.gwt.rpc` policy hash).
- **Testing Approach**:
  1. Request `/intranet-debug/intranet/rpcPolicyManifest/manifest.txt` to list all compiled GWT-RPC services and policy strong names.
  2. Request `/intranet-debug/intranet/symbolMaps/<PERMUTATION_HASH>.symbolMap` to map every obfuscated JS function in `.cache.js` back to its original Java signature.

---

## Directory Structure

```
gwt-vulnerable-lab/
|-- pom.xml                                   # Maven build descriptor
|-- Dockerfile                                # Multi-stage Docker build
|-- docker-compose.yml                        # Docker Compose deployment
|-- README.md                                 # Documentation & testing walkthrough
`-- src/
    `-- main/
        |-- java/com/apex/intranet/
        |   |-- client/
        |   |   |-- ApexIntranet.java         # GWT EntryPoint & deferred loading
        |   |   |-- dto/                      # Serializable RPC data transfer objects
        |   |   |-- service/                  # GWT-RPC synchronous & asynchronous service interfaces
        |   |   `-- ui/                       # GWT user interface views & components
        |   `-- server/
        |       |-- db/                       # H2 database connection & seed initializer
        |       `-- service/                  # GWT-RPC servlet implementations
        |-- resources/
        |   |-- com/apex/intranet/
        |   |   `-- ApexIntranet.gwt.xml      # GWT module & permutation configuration
        |   `-- schema.sql                    # Initial SQL schema & mock records
        `-- webapp/
            |-- index.html                    # HTML bootstrap
            |-- css/intranet.css              # Corporate stylesheet
            `-- WEB-INF/web.xml               # Servlet and URL pattern mappings
```
