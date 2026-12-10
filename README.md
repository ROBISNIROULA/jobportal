# Job Portal & Recruitment System

A simplified Indeed/LinkedIn-style job portal with three roles: **Job Seeker**, **Employer** and **Admin**.
The backend is a stateless REST API secured with **JWT**. The frontend is plain HTML, CSS and JavaScript
that calls the API with `fetch()`.

Built as a Java course project (Spring Boot, Spring Security, Spring Data JPA, MySQL).

---

## Features

**Job Seeker**
- Register and log in
- Create a profile (phone, headline, summary, skills) and upload a CV (PDF, max 2MB)
- Search and filter jobs by keyword, location and job type
- Apply to jobs with an optional cover letter, and track application status
- Save and unsave jobs

**Employer**
- Register and log in
- Create and edit a company profile
- Post, edit and delete jobs
- View applicants for a job (email, phone, cover letter) and download their CVs
- Shortlist or reject applications

**Admin**
- View statistics (users, jobs, applications, applications by status)
- Enable or disable users
- View and delete companies and job postings

---

## Tech stack

| Layer | Technology |
|---|---|
| Language / build | Java (17+, developed on 21), Maven |
| Framework | Spring Boot, Spring MVC (`@RestController`) |
| Security | Spring Security, JWT (jjwt), BCrypt, role-based authorization |
| Persistence | Spring Data JPA, Hibernate, MySQL 8 |
| Validation | Jakarta Bean Validation |
| Frontend | HTML, CSS, vanilla JavaScript (`fetch`) |
| IDE / tools | Spring Tool Suite 4, SQLyog, Postman |

---

## Architecture: decoupled ("headless") MVC

```
Browser (HTML/CSS/JS)  --fetch + JWT header-->  REST Controllers  -->  Services  -->  Repositories  -->  MySQL
        View                                      Controller                              Model (JPA entities)
```

- **Model:** JPA entities
- **Controller:** `@RestController` classes that return JSON
- **View:** static HTML/JS pages in `src/main/resources/static`, which render the data in the browser

Request flow: `JwtAuthFilter` validates the token, then `authorizeHttpRequests` checks the role, then the controller
calls the service, which applies business rules and ownership checks, then the repository talks to the database.
Entities never leave the service layer: controllers return DTOs.

### Project structure

```
src/main/java/com/jobportal/recruitment
├── config/       SecurityConfig (filter chain, CORS, password encoder), AdminSeeder
├── controller/   Auth, Company, Job, Profile, Application, SavedJob, Admin
├── dto/          request and response objects (the API contract)
├── entity/       User, Company, Job, JobSeekerProfile, Application, SavedJob, enums
├── exception/    GlobalExceptionHandler, ResourceNotFoundException
├── repository/   Spring Data JPA interfaces
├── security/     JwtUtil, JwtAuthFilter
└── service/      business logic and ownership checks

src/main/resources
├── application.properties          non-secret settings
├── secrets.properties.example      template for the secret settings
└── static/       index, login, register, profile, applications, saved,
                  company, my-jobs, applicants, admin (.html), css/, js/api.js
```

### Database tables (created automatically by Hibernate)

`users`, `companies`, `jobs`, `job_seeker_profiles`, `applications`, `saved_jobs`

---

## Setup

### Prerequisites
- JDK 17 or newer
- Maven (or the one bundled with STS4)
- MySQL 8 running locally

### 1. Configure

Non-secret settings are already in `src/main/resources/application.properties`.

Secrets are kept out of the repository. Copy `src/main/resources/secrets.properties.example`
to `src/main/resources/secrets.properties` and fill in your own values:

```properties
spring.datasource.password=your_mysql_password
app.jwt.secret=a-random-string-of-at-least-32-characters
app.admin.password=choose-an-admin-password
```

`secrets.properties` is listed in `.gitignore` and is never committed. The database is created
automatically on first run (`createDatabaseIfNotExist=true`). If your MySQL username is not `root`,
change `spring.datasource.username` in `application.properties`.

### 2. Run
- STS4: right-click the project, then **Run As → Spring Boot App**
- or: `mvn spring-boot:run`

### 3. Open
`http://localhost:8080/`

The admin account (`app.admin.email` in `application.properties`, password from `secrets.properties`)
is created automatically on first startup. Register job seekers and employers from the **Register** page.

---

## API reference

All endpoints are under `/api`. Protected endpoints need the header `Authorization: Bearer <token>`.
Errors are always JSON: `{"status": 400, "message": "..."}`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register (JOB_SEEKER or EMPLOYER) |
| POST | `/auth/login` | Public | Log in, returns a JWT |
| GET | `/jobs` | Public | Search jobs (`keyword`, `location`, `type`) |
| GET | `/jobs/{id}` | Public | Job details |
| GET | `/jobs/mine` | Employer | My job postings |
| POST | `/jobs` | Employer | Post a job |
| PUT | `/jobs/{id}` | Employer (owner) | Edit a job |
| DELETE | `/jobs/{id}` | Employer (owner) | Delete a job |
| GET | `/jobs/{jobId}/applications` | Employer (owner) | Applicants for a job |
| POST | `/companies` | Employer | Create company profile |
| GET | `/companies/me` | Employer | My company |
| PUT | `/companies/me` | Employer | Update my company |
| PUT | `/profile` | Job Seeker | Create or update profile |
| GET | `/profile/me` | Job Seeker | My profile |
| POST | `/profile/cv` | Job Seeker | Upload CV (multipart, PDF) |
| GET | `/profile/cv` | Job Seeker | Download my CV |
| POST | `/applications` | Job Seeker | Apply to a job |
| GET | `/applications/mine` | Job Seeker | My applications and statuses |
| PATCH | `/applications/{id}/status` | Employer (owner) | SHORTLISTED or REJECTED |
| GET | `/applications/{id}/cv` | Employer (owner) | Download an applicant's CV |
| GET | `/saved-jobs` | Job Seeker | My saved jobs |
| POST | `/saved-jobs/{jobId}` | Job Seeker | Save a job |
| DELETE | `/saved-jobs/{jobId}` | Job Seeker | Remove a saved job |
| GET | `/admin/stats` | Admin | Platform statistics |
| GET | `/admin/users` | Admin | All users |
| PATCH | `/admin/users/{id}/enabled` | Admin | Enable or disable a user |
| GET | `/admin/companies` | Admin | All companies |
| DELETE | `/admin/companies/{id}` | Admin | Delete a company and its data |
| GET | `/admin/jobs` | Admin | All jobs |
| DELETE | `/admin/jobs/{id}` | Admin | Delete a job and its data |

---

## Security design

- **Stateless JWT authentication:** no server-side session. Login returns a signed token containing the email, role and expiry.
  `JwtAuthFilter` verifies it on every request.
- **Passwords** are hashed with BCrypt (salted, slow by design).
- **Role-based authorization** in `SecurityConfig`, plus **ownership checks** in services
  (an employer can only touch their own jobs, applicants and applications).
- **No self-service admin:** public registration rejects the ADMIN role. The admin is seeded from configuration.
- **DTOs** keep password hashes and internal fields out of responses.
- **CSRF protection is disabled** because authentication uses the `Authorization` header, not cookies.
- **CORS** is limited to configured origins for `/api/**`.
- **File uploads:** PDF only (extension and `%PDF` signature), 2MB limit, random stored file names, served only through
  authorized endpoints.
- **Secrets** (database password, JWT secret, admin password) live in a git-ignored `secrets.properties` file,
  not in the repository.
- **Frontend:** all user-supplied text is escaped before insertion into HTML (XSS protection).
  The token is kept in `localStorage`. This is simple and fits header-based auth, but any script injected into the page
  could read it. HttpOnly cookies are the alternative and would require CSRF protection.

---

## Known limitations and future improvements

- A disabled user's existing token stays valid until it expires (stateless tokens cannot be recalled).
  Possible fixes: a database check in the filter, short-lived access tokens with refresh tokens, or a revocation list.
- No pagination on list endpoints.
- No refresh tokens.
- CVs are stored on local disk. A cloud deployment would use object storage such as S3.
- Production deployments should provide secrets through environment variables instead of a properties file.
- No automated tests yet.
- Hiring workflow ends at SHORTLISTED or REJECTED. Interview and offer stages could be added as further statuses.
