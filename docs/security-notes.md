# AutoLoc — Spring Security Verification

The API uses HTTP Basic authentication and in-memory users intended **only for local classroom practice**. BCrypt hashes the sample passwords in memory.

- Anonymous GET `/api/public/ping`: 200.
- Anonymous GET `/api/hello`: 401 Unauthorized (not authenticated).
- `student` (USER) GET `/api/hello`: 200.
- `student` (USER) GET `/api/admin/report`: 403 Forbidden (authenticated but insufficient privileges).
- `admin` (ADMIN) GET `/api/admin/report`: 200.

`/api/admin/**` must be checked before the broader `/api/**` rule or the broad rule could incorrectly authorize access. `/actuator/health` and `/actuator/prometheus` are public in this *local-only* lab so Prometheus can scrape them.

The accounts are recreated at every startup and are not persisted to MySQL. A production system would store user records with password hashes and roles, load them through `UserDetailsService`, secure management endpoints, and consider session/authentication design and CSRF protection.

## Manual verification (Windows PowerShell; use curl.exe, not curl alias)

```powershell
curl.exe -i http://localhost:8080/api/public/ping
curl.exe -i http://localhost:8080/api/hello
curl.exe -i -u student:student123 http://localhost:8080/api/hello
curl.exe -i -u student:student123 http://localhost:8080/api/admin/report
curl.exe -i -u admin:admin123 http://localhost:8080/api/admin/report
```

Create report evidence with Postman responses `200`, `401`, and `403`. Never include real credentials in screenshots.
