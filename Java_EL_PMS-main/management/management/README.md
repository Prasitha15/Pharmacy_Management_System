# PharmaPlus

A simple pharmacy management application built with Spring Boot and Thymeleaf.

## Features

- Role-based login for administrator, manager, and pharmacist
- Barcode/QR lookup and browser camera scanning
- Stock, sales, billing, prescriptions, suppliers, alerts, reports, charts, and audit logs
- BCrypt passwords and environment-based secrets
- REST APIs under `/api`
- Docker and cloud-ready container deployment

## Run locally

1. Copy `.env.example` to `.env` and replace the placeholder values.
2. Run:

   ```powershell
   mvn spring-boot:run
   ```

The `.env` file is ignored by Git and is loaded automatically by the application.
Never commit real passwords or email credentials.

Open `http://localhost:8080`. Sign in with `admin`, `manager`, or `pharmacist`.

The application uses MySQL. Set `DATABASE_URL`, `DATABASE_USERNAME`, and
`DATABASE_PASSWORD` in `.env`. The default URL expects MySQL on
`localhost:3306` with a database named `pharmacymanagement`.

## Docker

```powershell
$env:ADMIN_PASSWORD = "choose-a-strong-password"
$env:MANAGER_PASSWORD = "choose-a-strong-password"
$env:PHARMACIST_PASSWORD = "choose-a-strong-password"
$env:DATABASE_PASSWORD = "choose-a-mysql-password"
$env:MYSQL_ROOT_PASSWORD = "choose-a-root-password"
.\mvnw.cmd package
docker compose up --build
```

## Cloud

The included `render.yaml` can be used with Render Blueprint deployment. Create
the three application passwords and MySQL connection variables in the cloud
provider, then deploy the Docker image.
