<p align="center">
  <img src="docs/unity-bank-logo.svg" alt="Unity Bank — Two-Universe Digital Banking & Unity Pay UPI Platform" width="100%" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-0c1b30?style=flat-square" alt="Java 17" />
  <img src="https://img.shields.io/badge/Jakarta%20Servlet-6.0-1d4f91?style=flat-square" alt="Jakarta Servlet 6" />
  <img src="https://img.shields.io/badge/Apache%20Tomcat-10.1-132c4e?style=flat-square" alt="Tomcat 10.1" />
  <img src="https://img.shields.io/badge/Database-MariaDB%20%2F%20MySQL-156947?style=flat-square" alt="MariaDB / MySQL" />
  <img src="https://img.shields.io/badge/QR%20Engine-ZXing%203.5.3-9f7225?style=flat-square" alt="ZXing" />
  <img src="https://img.shields.io/badge/PDF-OpenPDF%201.3.30-4f5b6b?style=flat-square" alt="OpenPDF" />
  <img src="https://img.shields.io/badge/Status-Academic%20Prototype-b98a36?style=flat-square" alt="Academic Prototype" />
</p>

> **Important Disclaimer:** **Unity Bank** and **Unity Pay** are **fictional academic prototypes** built solely for classroom and portfolio demonstration. This is **not** an RBI-licensed bank, does **not** connect to real NPCI/UPI/payment rails, and never stores real Aadhaar, PAN, or card CVV numbers. All accounts, transfers, balances, QR codes, and watermarked PDFs (`DEMO / NOT VALID`) are **simulated**.

---

## Two-Universe Experience (`Unity Bank` ↔ `Unity Pay`)

Inspired by modern dual-mode fintech apps, the platform separates **Core Banking** and **Everyday UPI Payments** into two visually distinct universes connected by a centered **`[ Bank | Unity Pay ]`** header pill with a smooth circular iris curtain transition — and even switches the browser tab favicon between universes.

| Universe | Palette | Purpose | Route |
|---|---|---|---|
| **Unity Bank** *(Core Banking)* | Deep Navy `#0c1b30`, Cobalt `#1d4f91`, Crisp White | Accounts, Deposits, Withdrawals, Transfers, FD/RD, Loans, Cards, KYC, Statements, Support & Admin Console | `/dashboard` |
| **Unity Pay** *(UPI App Shell)* | Warm Stone `#f6f5f0`, Graphite `#141b19`, Pine Emerald `#156947`, Antique Gold `#9f7225` | Standalone mobile-first UPI shell with floating bottom dock, live camera + paste QR scanner, dynamic fixed-amount QR, Equal/Custom **Split Bills**, **Collect Requests**, and animated payment success overlay | `/upi` |

<p align="left">
  <img src="docs/unity-pay-mark.svg" alt="Unity Pay" height="58" />
</p>

---

## Key Features

### Public Website
- Marketing home, Personal & Business banking pages, Products (Cards, Deposits, Loans), About, Contact, **10 Legal documents**, and **12 Bank Policies**.

### Customer Portal (`Unity Bank` Universe)
- **Instant Starter Onboarding:** Registering a customer automatically provisions an `ACTIVE` Demo Savings Account (`4.00% p.a.`) and primary `@unity` UPI handle so Deposit, Withdraw, Transfer, and Unity Pay work from minute one.
- **Core Ledger Operations:** Deposits, withdrawals, internal account-to-account transfers (atomic JDBC transactions with row locks & one-time form tokens), beneficiaries, mini-statements, and date-filtered ledgers.
- **Products & Services:** Fixed Deposits (FD) / Recurring Deposits (RD), Loan applications + live EMI calculator with synced sliders, Virtual Cards (no real CVV stored), Account Freeze/Closure requests, KYC tracker, Notifications, and Support Complaints.
- **Watermarked PDFs:** Server-generated transaction receipts, statements, and bank documents via **OpenPDF** stamped `DEMO / NOT VALID`.

### `Unity Pay` App (`UPI` Universe)
- **Wallet Hero & Quick Actions:** Masked/revealed balance, one-tap copy VPA pill, quick contacts row, and 8 demo billers/merchants.
- **Live Camera & Paste QR Scanner:** Uses `getUserMedia` + `BarcodeDetector` over HTTPS (`Permissions-Policy: camera=(self)`) plus manual `upi://pay?pa=...` URI paste fallback.
- **Dynamic Fixed-Amount QR:** Live **ZXing** SVG QR generator updating with optional fixed amount, download, share, and print standee mode.
- **Split Bills (Equal or Custom):** Splits across multiple friends, creates real `SPL...` collect requests in each friend's Unity Pay inbox, and tracks paid/pending/declined status.
- **Requests & Collect:** Send payment requests, approve incoming requests with 4-digit UPI PIN, or decline cleanly.
- **Payment Success Animation Overlay:** Full-screen animated SVG checkmark dialog (`?paid=<REF>`) with **PDF Receipt**, **Share Receipt**, **Split This Bill** (pre-fills Split tab), and **Done**.

### Admin & Manager Console
- Role-based dashboards (`ADMIN` full access vs `MANAGER` restricted from limit edits → `403`), Customers, Accounts, Requests, KYC queue, Deposits, Cards, Loans, Complaints, Documents, Content, Activity Logs, and live **`/admin/health`** observability console (`p50`/`p95`/`p99`, 5xx, 429 rate-limit counts, DB latency).

---

## Architecture & Engineering Practices

```mermaid
flowchart LR
    B[Browser / Phone HTTPS] --> F1[ObservabilityFilter<br/>X-Request-Id + JSON Logs]
    F1 --> F2[SecurityHeadersFilter<br/>CSP script-src 'self' + HSTS]
    F2 --> F3[RateLimitFilter<br/>429 Burst Protection]
    F3 --> F4[RoleAccessFilter<br/>Strict RBAC]
    F4 --> S[57 Jakarta Servlets]
    S --> SV[Service Layer<br/>Atomic Txns + Business Rules]
    SV --> D[DAOs + Idempotency Keys]
    D --> P[DBConnection Pool<br/>12 Pooled Connections]
    P --> DB[(MariaDB / MySQL<br/>21 Tables)]
```

Highlights from the **35-Practice Production Checklist** implemented cleanly without bloat:
- **Zero-Dependency JDBC Connection Pool** inside `DBConnection.java` (cuts DB latency to `0–1 ms` locally).
- **DB-Backed Idempotency Keys** (`idempotency_keys`) preventing duplicate UPI/collect payments.
- **Strict CSP (`script-src 'self'`)** — zero inline `<script>` tags or `on*=` attributes anywhere in 61 JSP/JSPF files.
- **BCrypt** hashed passwords & 4-digit transaction PINs, **CSRF** tokens, one-time form tokens, `HttpOnly` + `SameSite=Lax` cookies.
- **Mobile-First Polish:** `-webkit-tap-highlight-color: transparent`, `user-select: none` on interactive chrome, zero heavy scroll-frame `backdrop-filter` blur, cache-busted static assets, gzip compression enabled on Tomcat.
- **Pure Canvas Charts** (animated bar & doughnut charts, zero external CDN dependencies) + **SVG Sprites**.

---

## Synthetic Dataset (`database_unity_seed_500.sql`)

| Entity | Count / Breakdown |
|---|---|
| Customers | `500` synthetic users |
| Accounts | `501` (`300 SAVINGS`, `100 CURRENT`, `75 SALARY`, `25 SENIOR_SAVINGS`, `0` negative balances) |
| Ledger Transactions | `5,000` balanced rows (`3,973` unique counting paired transfers once) |
| KYC Records | `400 VERIFIED`, `60 PENDING`, `25 REJECTED`, `15 UNDER_REVIEW` |
| UPI Handles & Billers | `500` `@unity` handles + `8` demo billers/merchants |
| Branches / Cards / FDs / Loans | `6` branches · `221` cards · `120` FDs · `60` loans · `240` docs · `40` complaints |
| Content | `10` Legal documents · `12` Bank policies |

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & Build | Java 17, Maven 3.8+ |
| Web Tier | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0, Apache Tomcat 10.1.x |
| Frontend | Vanilla CSS (two design systems), Vanilla JS (CSP-safe), Canvas Charts, SVG Icons |
| Database | MariaDB 10.11+ / MySQL 8.0.16+ (21 tables, pooled JDBC via MySQL Connector/J 8.3.0) |
| Security & Docs | jBCrypt 0.4, OpenPDF 1.3.30, ZXing Core 3.5.3 |

---

## Quick Local Setup

### 1. Prerequisites
- **JDK 17+**, **Maven 3.8+**, **Apache Tomcat 10.1.x** *(do not use Tomcat 9)*, **MySQL 8.0.16+** or **MariaDB 10.11+**

### 2. Import Database Scripts (in order)
```sql
SOURCE database.sql;
SOURCE database_unity_upgrade.sql;
SOURCE database_unity_seed_500.sql;
SOURCE database_upi_prod_upgrade.sql;
```
> **Warning:** `database.sql` drops and recreates tables. Only run on a local demo database.

### 3. Configure Environment Variables
Defaults live in `src/main/resources/db.properties` (`root` / empty password). Override via environment variables:
```text
BANK_DB_URL=jdbc:mysql://127.0.0.1:3306/bank_management_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
BANK_DB_USERNAME=root
BANK_DB_PASSWORD=<your_password>
```

### 4. Build & Run
```bash
mvn clean package
# Deploy target/bank-system.war to Tomcat 10.1 webapps/
```
Open:
- Public site: `http://localhost:8080/bank-system/home`
- Customer login: `http://localhost:8080/bank-system/login`
- Unity Pay (UPI): `http://localhost:8080/bank-system/upi`
- Admin login: `http://localhost:8080/bank-system/admin/login`
- Health probe: `http://localhost:8080/bank-system/health`

### 5. Demo Credentials (Classroom / Demo Only)

| Role | Login | Password | UPI ID | PIN |
|---|---|---|---|---|
| Admin | `admin@unitybank.demo` (or `admin`) | `Admin@123` | — | — |
| Manager | `manager@unitybank.demo` | `Manager@123` | — | — |
| Customer | `customer@unitybank.demo` | `Customer@123` | `aarav@unity` | `1234` |
| Customer | `rahul@example.com` | `Customer@123` | `rahul@unity` | `1234` |
| Customer | `priya@example.com` | `Customer@123` | `priya@unity` | `1234` |
| Customer | `amit@example.com` | `Customer@123` | `amit@unity` | `1234` |

---

## Cloud Deployment (`Dockerfile` Included)

Because this application runs on **Java 17 + Jakarta Servlet 6 + Apache Tomcat 10.1 WAR + MariaDB/MySQL**, it requires a container host rather than a static/serverless platform like Vercel. A multi-stage [`Dockerfile`](Dockerfile) is included for one-click deployment on **Railway**, **Render**, or **Fly.io**:

1. Provision a managed **MySQL/MariaDB** database and import the 4 SQL scripts above.
2. Deploy this repository using the included `Dockerfile` (exposes port `8080`).
3. Set `BANK_DB_URL`, `BANK_DB_USERNAME`, and `BANK_DB_PASSWORD`.

---

## Backup & Maintenance
- Windows PowerShell backup helper: `scripts/backup_db.ps1`
- Synthetic 500-customer seed generator: `scripts/generate_unity_seed.py`
