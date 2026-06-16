# Migration Command Center POC

This project discovers Spring services from local repositories, stores their
relationships in PostgreSQL, checks which services are registered in Eureka,
and displays the resulting dependency graph in a React UI.

## How the application works

1. `eureka-server` runs the service registry on port `8761`.
2. `auth-service`, `payment-service`, `repository-scanner-service`, and
   `migration-command-center` register themselves with Eureka.
3. A request to `POST /scanner/scan` tells `repository-scanner-service` which
   folder contains the repositories to inspect.
4. The scanner reads each repository's `pom.xml` or `build.gradle` and its
   `application.yml`, `application.yaml`, or `application.properties`.
5. It extracts `spring.application.name` and entries below `services`.
6. It sends discovered applications and dependencies to
   `migration-command-center` on port `8080`.
7. `migration-command-center` stores the data in PostgreSQL.
8. `GET /graph` combines the stored dependency data with Eureka's currently
   registered services. Each service is marked `UP`, `DOWN`, or `IMPACTED`.
9. `migration-ui` requests `/graph` every two seconds and renders it using
   React Flow.

## Components and ports

| Component | Port | Purpose |
| --- | ---: | --- |
| `migration-ui` | 5173 | React graph UI |
| `eureka-server` | 8761 | Service registry |
| `migration-command-center` | 8080 | Database and graph API |
| `repository-scanner-service` | 8081 | Repository scanner API |
| `payment-service` | 8085 | Sample service |
| `auth-service` | 8086 | Sample dependency service |
| PostgreSQL | 5432 | Application and dependency storage |

## Install on the other laptop

- JDK 17
- Node.js 20.19 or newer
- PostgreSQL
- Maven 3.9.x
- Git, if transferring through a repository

The included Windows Maven wrapper currently fails on some machines with
`Cannot index into a null array`. Installing Maven and using `mvn` is the
reliable option unless the wrapper scripts are regenerated.

## Changes required after moving

### 1. PostgreSQL configuration

Create the database:

```sql
CREATE DATABASE migration_center;
```

Then edit:

`migration-command-center/src/main/resources/application.yml`

Change these values to match the destination laptop:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/migration_center
    username: postgres
    password: YOUR_POSTGRES_PASSWORD
```

The current password `123456789` is machine-specific and should be replaced.
For a shared or production setup, use environment variables instead of storing
the password in source code.

### 2. Repository scan path

The scanner path is supplied in the request and must point to the new laptop's
copied `repos` directory. Do not reuse an old `C:\Users\rohan\...` path.

From the POC root:

```powershell
$repos = (Resolve-Path .\repos).Path
$body = @{ rootPath = $repos } | ConvertTo-Json
Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8081/scanner/scan `
  -ContentType application/json `
  -Body $body
```

### 3. Hostnames

No hostname changes are needed when every component runs on the same laptop.
The existing `localhost` URLs are correct for that setup.

If components run on different laptops, replace `localhost` with the server's
LAN IP address in:

- Every service's `eureka.client.service-url.defaultZone`
- The two command-center URLs in `RepositoryScannerService.java`
- The graph URL in `migration-ui/src/App.jsx`
- The auth-service URL in `repos/payment-service/.../application.yml`

Also allow the required ports through the operating system firewall.

## Start the application

Open a separate terminal for each process and start them in this order.

```powershell
cd eureka-server
mvn spring-boot:run
```

```powershell
cd migration-command-center
mvn spring-boot:run
```

```powershell
cd repos\auth-service
mvn spring-boot:run
```

```powershell
cd repos\payment-service
mvn spring-boot:run
```

```powershell
cd repository-scanner-service
mvn spring-boot:run
```

```powershell
cd migration-ui
npm.cmd ci
npm.cmd run dev
```

Open:

- UI: `http://localhost:5173`
- Eureka dashboard: `http://localhost:8761`

If PowerShell blocks `npm.ps1`, use `npm.cmd` as shown above.

## What to transfer

Transfer the source directories, `.mvn` directories, Maven wrapper scripts,
`pom.xml` files, `package.json`, and `package-lock.json`.

The following generated folders are not required:

- `target`
- `migration-ui/node_modules`
- `migration-ui/dist`
- `out`
- `.idea`

Run `npm.cmd ci` and Maven builds on the destination laptop to recreate them.
