# Loan Origination System (LOS)

Portfolio-ready Java Spring Boot + React + MySQL project.

## Features
- Customer registration and JWT login
- Customer loan application, personal loan listing, loan details
- Officer/admin application review and approve/reject decisions
- EMI calculation and repayment schedule on approval
- Admin dashboard totals
- Role-based backend API authorization, validation, error responses
- React UI for customer and officer workflows

## Prerequisites
Java 17+, Maven 3.9+, Node.js 20+, MySQL 8+.

## Database
```sql
CREATE DATABASE loan_origination;
```

## Backend
```bash
cd backend
# Set DB_URL, DB_USER, DB_PASSWORD and JWT_SECRET in your environment.
# JWT_SECRET must be at least 32 characters.
mvn spring-boot:run
```
Defaults for local development: DB_URL=jdbc:mysql://localhost:3306/loan_origination, DB_USER=root, DB_PASSWORD=(empty).
Set `JWT_SECRET` explicitly for real use. Example (PowerShell):
```powershell
$env:DB_PASSWORD="your-password"
$env:JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters"
mvn spring-boot:run
```

## Frontend
```bash
cd frontend
npm install
npm run dev
```
Visit http://localhost:5173

## Create officer/admin users
Register normally as a CUSTOMER, then for **local development only** change role using MySQL:
```sql
UPDATE users SET role='OFFICER' WHERE email='officer@example.com';
```
Log in again to get a new JWT. Do not expose role modification to customers.

## API routes
- POST /api/auth/register
- POST /api/auth/login
- POST /api/loans (CUSTOMER)
- GET /api/loans/my (CUSTOMER)
- GET /api/loans/{id} (owner or staff)
- GET /api/loans (OFFICER/ADMIN)
- PATCH /api/loans/{id}/decision (OFFICER/ADMIN)
- GET /api/loans/{id}/schedule (owner or staff)
- GET /api/admin/dashboard (OFFICER/ADMIN)

## Notes
This is an educational portfolio project, not a production banking platform. It does not integrate KYC, real credit checks, disbursement, real payments, file storage, audit compliance or banking infrastructure. Loan approval is a manual officer decision. Monetary calculations use BigDecimal; repayment schedule uses a fixed annual interest rate, monthly compounding and rounding. For production: migrations, audit logging, rate limiting, refresh tokens, robust access controls, monitoring, testing, HTTPS, secret management, and compliance reviews are required.
