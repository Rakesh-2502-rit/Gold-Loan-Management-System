# AurumVault — Gold Loan Management System

A full-stack, banking-grade **Gold Loan Management System** built with **Java 17+ / Jakarta Servlets (Tomcat 10.1)**, **JDBC**, **MySQL 8**, **Maven**, **Bootstrap 5**, and **Chart.js** following strict **MVC architecture**.

---

## 1. Architecture & Directory Structure

```text
gold-loan-management-system/
├── pom.xml
├── README.md
├── database/
│   └── gold_loan_db.sql
├── src/main/java/com/goldloan/
│   ├── controller/     # Servlets (Login, Logout, Dashboard, Customer, Gold, Loan, Repayment, Report)
│   ├── dao/            # PreparedStatement JDBC DAOs (Admin, Customer, Gold, Loan, Repayment, Dashboard)
│   ├── filter/         # AuthFilter (Session Guard, Security Headers, CSRF Protection)
│   ├── model/          # Domain Entities (Admin, Customer, GoldDetail, Loan, Repayment, DashboardStats)
│   ├── service/        # Business Logic & Transactions (Auth, GoldValuation, Loan, Repayment)
│   └── util/           # AppConfig, DBConnection, PasswordUtil (BCrypt), CsrfUtil, ValidationUtil
├── src/main/resources/
│   └── application.properties.example
├── src/main/webapp/
│   ├── index.jsp, login.jsp, dashboard.jsp, error.jsp
│   ├── customers/      # list.jsp, form.jsp, view.jsp
│   ├── gold/           # list.jsp, form.jsp
│   ├── loans/          # list.jsp, apply.jsp, view.jsp, receipt.jsp
│   ├── repayments/     # index.jsp, receipt.jsp
│   ├── reports/        # index.jsp
│   ├── css/banking-theme.css
│   ├── js/app.js
│   ├── images/vault-crest.svg
│   └── WEB-INF/
│       ├── web.xml
│       └── jspf/       # layout-top.jspf, layout-bottom.jspf
└── src/test/java/com/goldloan/service/BusinessLogicTest.java
```

---

## 2. Key Features Implemented

- **Admin Security & Authentication**: BCrypt password hashing (`jbcrypt`), session fixation protection, 30-minute session timeout, HTTP-only session cookies, `AuthFilter` blocking unauthenticated requests, and synchronizer-token CSRF validation on all POST actions.
- **Executive Dashboard**: Live MySQL aggregates (total customers, total loans, active/pending loans, total principal, repayments collected, outstanding balance, pledged gold collateral), interactive Chart.js doughnut & monthly collection bar charts, recent customers, and recent transactions.
- **Customer Management**: Full CRUD, search by ID/Code/Name/Phone, duplicate phone & email prevention, masked KYC ID reference storage, and referential integrity check blocking deletion if linked gold/loan records exist.
- **Gold Pledge Management**: Supports multiple gold items per customer/loan, `BigDecimal` valuation (`Net Weight × Market Price Per Gram × Purity %`), carat-to-purity mapping (`24K=100%`, `22K=91.67%`, `20K=83.33%`, `18K=75%`, etc.), and status tracking (`AVAILABLE`, `PLEDGED`, `RELEASED`).
- **Loan Underwriting & Simple Interest**: Configurable LTV percentage (`loan.ltv.percentage`, default `75.00%`), server-side validation preventing loan sanction above eligible LTV limit, `BigDecimal` simple interest (`P × R × (Months/12) / 100`), full lifecycle (`PENDING`, `APPROVED`, `REJECTED`, `ACTIVE`, `CLOSED`), and printable loan sanction receipts.
- **Transactional Repayments**: Row-level `SELECT ... FOR UPDATE` database transactions, single-use submission nonce preventing duplicate payments, overpayment rejection, partial & full repayment support, automatic loan closure (`CLOSED`) & gold release (`RELEASED`) on zero balance, and printable transaction vouchers.
- **Dynamic Reports & CSV Export**: Customer, Active Loan, Closed Loan, Pending Loan, Repayment, Daily Collection, and Outstanding Balance reports with date/search filters, print formatting, and RFC-safe CSV downloads.

---

## 3. Database Configuration (MySQL)

1. Ensure MySQL Server 8.x is running on `localhost:3306`.
2. Initialize the database and sample records:
   ```bash
   mysql -u root -p < database/gold_loan_db.sql
   ```
3. Configure credentials via **environment variables** (recommended) or copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`:
   - `GOLDLOAN_DB_URL` (default: `jdbc:mysql://localhost:3306/gold_loan_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`)
   - `GOLDLOAN_DB_USER` (default: `root`)
   - `GOLDLOAN_DB_PASSWORD` (your MySQL password)
   - `GOLDLOAN_LTV_PERCENTAGE` (default: `75.00`)

---

## 4. Sample Admin Login Credentials

| Role | Username | Password |
| :--- | :--- | :--- |
| Chief Manager | `admin` | `Admin@123` |
| Loan Officer | `manager` | `Manager@123` |

*(Passwords are stored strictly as BCrypt hashes in the `admin` table.)*

---

## 5. Build & Deploy to Apache Tomcat 10.1

1. Build the WAR artifact:
   ```bash
   mvn clean test package
   ```
2. Copy `target/gold-loan-management-system.war` into `<TOMCAT_HOME>/webapps/`.
3. Set database environment variables (`GOLDLOAN_DB_USER`, `GOLDLOAN_DB_PASSWORD`, etc.) in `<TOMCAT_HOME>/bin/setenv.bat` (or `setenv.sh`).
4. Start Tomcat (`<TOMCAT_HOME>/bin/startup.bat`) and open:
   `http://localhost:8080/gold-loan-management-system/`

---

## 6. Importing into Eclipse IDE

1. Open **Eclipse IDE for Enterprise Java and Web Developers**.
2. Go to **File → Import → Maven → Existing Maven Projects**.
3. Browse to `gold-loan-management-system/` and click **Finish**.
4. Ensure Project Facets / Build Path uses **Java 17+** and **Apache Tomcat v10.1** Server Runtime.
5. Right-click project → **Run As → Run on Server** → select **Apache Tomcat v10.1**.

---

## 7. Testing Checklist

1. **Auth Guard**: Visit `/dashboard` unauthenticated → redirects to `/login`. Login with wrong password → blocked; login with `admin` / `Admin@123` → opens Dashboard; logout → invalidates session.
2. **Customers**: Add customer, test duplicate phone validation, search by ID/name/phone, update address, verify delete is blocked for customers with loans and succeeds for customers with no linked records.
3. **Gold Vault**: Add 22K and 24K gold items, verify `BigDecimal` valuation, edit available item, verify pledged item cannot be edited/deleted.
4. **Loans**: Create loan selecting multiple gold items; verify principal > 75% LTV is rejected; submit valid loan (`PENDING`); approve & disburse (`ACTIVE`); test reject flow returns gold to `AVAILABLE`; print loan receipt.
5. **Repayments**: Search `GL-2026-0001`, record partial payment (verify balance decreases), test overpayment rejection, record full remaining balance (verify status becomes `CLOSED` and gold becomes `RELEASED`), print payment receipt.
6. **Reports & Dashboard**: Verify all 7 report tabs, date/search filters, CSV export downloads, and updated dashboard KPIs & charts.

---

## 8. Production Cloud Deployment (Vercel + Render Docker + Cloud MySQL)

This project uses a three-tier cloud deployment architecture without rewriting the existing Servlet/JSP UI:
- **Database:** Managed Cloud MySQL (e.g., Aiven for MySQL, TiDB Cloud, Railway MySQL) initialized with `database/schema_cloud.sql`.
- **Backend (`Dockerfile` + `render.yaml`):** Java 21 + Apache Tomcat 10.1 container deployed on **Render** (`ROOT.war`), exposing `/health` and reading `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `DB_SSL_MODE`, `ALLOWED_ORIGINS`, and `COOKIE_SECURE`.
- **Frontend (`vercel.json`):** Static CSS/JS/images served from **Vercel** Edge CDN, with HTTPS rewrites forwarding dynamic Servlet/JSP routes cleanly to the Render backend.

### Production Environment Variables (Render)
| Variable | Description | Example |
| :--- | :--- | :--- |
| `DB_HOST` | Managed MySQL hostname | `mysql-xxxx.aivencloud.com` |
| `DB_PORT` | MySQL port | `3306` (or provider port) |
| `DB_NAME` | Target database name | `gold_loan_db` / `defaultdb` |
| `DB_USERNAME` | Database username | *(from provider)* |
| `DB_PASSWORD` | Database password | *(secret — never commit)* |
| `DB_SSL_MODE` | TLS mode for JDBC | `REQUIRED` |
| `ALLOWED_ORIGINS` | Allowed Vercel origin(s) | `https://your-app.vercel.app` |
| `COOKIE_SECURE` | Secure flag on session cookies | `true` |

### Cloud Deployment Steps
1. **Push to GitHub:** Initialize Git (`git init`), verify `.gitignore` excludes `.env`, `application.properties`, and `target/`, commit, and push to a GitHub repository.
2. **Provision Cloud MySQL & Import Schema:** Create a managed MySQL 8 database and import `database/schema_cloud.sql` (using MySQL Workbench or `mysql -h <DB_HOST> -P <DB_PORT> -u <DB_USERNAME> -p <DB_NAME> < database/schema_cloud.sql`).
3. **Deploy Backend on Render:** Create a **New Web Service** on Render linked to your GitHub repo (`Docker` runtime via `Dockerfile` / `render.yaml`), configure the environment variables above, deploy, and verify `https://<your-backend>.onrender.com/health` returns `{"status":"UP","database":"CONNECTED"}`.
4. **Update `vercel.json` & Deploy Frontend on Vercel:** Replace `https://YOUR-RENDER-BACKEND.onrender.com` in `vercel.json` with your Render backend URL, commit/push, and import the repo in Vercel (or run `vercel --prod`). Set `ALLOWED_ORIGINS` on Render to your final `https://<your-app>.vercel.app` URL and test login + CRUD end-to-end.

