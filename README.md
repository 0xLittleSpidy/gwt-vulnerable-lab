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
