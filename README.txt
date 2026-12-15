GAME99 — PHASE 2 DEVELOPMENT BUILD

WHAT IS INCLUDED
- Responsive login and registration screens.
- Java 17 / Spring Boot REST API.
- H2 file-backed database; user accounts persist locally.
- BCrypt password hashing.
- Server-side HTTP session login/logout.
- Player dashboard with account name and demo points.
- Two original demo mini-games: Lucky Spin and Number Pick.
- Admin users endpoint and a basic admin screen.
- All points are virtual demo points only: non-transferable, no cash value, no deposits, withdrawals, wagers or payouts.

RUN THE JAVA BACKEND
1. Install JDK 17 or newer and Maven.
2. Open a terminal in Game99/backend.
3. Run: mvn spring-boot:run
4. API status: http://localhost:8080/api/status

RUN THE FRONTEND
Use a local static server so browser requests can reach the API. For example, from Game99/frontend:
  python -m http.server 5500
Then open http://localhost:5500/index.html
Do not open pages as file:// URLs. The backend allows localhost:5500 and 127.0.0.1:5500.

ADMIN ACCESS
The initial registration flow creates PLAYER accounts. To grant a trusted operator admin access during local development, open the H2 database using a compatible H2 console/client and update that account's role column to ADMIN. Example SQL:
  UPDATE USERS SET ROLE='ADMIN' WHERE EMAIL='your-admin-email@example.com';
Then log in with that account and open /admin.html.
Do not expose an admin account or database console publicly.

IMPORTANT LIMITATIONS / BEFORE PUBLIC LAUNCH
- This is a development prototype, not a production-ready gaming or financial service.
- Password reset, email verification, rate limiting, CSRF hardening, audit logs, account lockout, admin role-management UI, automated tests and production deployment configuration remain to be implemented.
- The demo games use server-generated random outcomes but are for entertainment/testing only.
- Do not connect real-money deposits, withdrawals, wagering or payouts without specialist legal, licensing, payment-security and compliance review for each operating jurisdiction.
- Use original artwork and branding; this project is an independent implementation, not a copy of third-party source code or assets.
