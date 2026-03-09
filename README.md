# GitHub Organization Access Report Service

A Spring Boot microservice designed to connect to the GitHub API and generate a structured JSON report detailing which users have access to which repositories within a specified organization.

## Architecture & Design Decisions

To meet the scaling requirements of handling 100+ repositories and 1000+ users efficiently, this service avoids sequential, blocking API calls.

Instead, it implements a **Layered Architecture** utilizing a **Scatter-Gather Concurrency Pattern**:
1. **Non-Blocking Client:** Utilizes Spring WebFlux's `WebClient` for efficient, non-blocking outbound HTTP requests to the GitHub API.
2. **Concurrent Fetching (Scatter):** After retrieving the initial list of repositories, the service dispatches asynchronous tasks using `CompletableFuture` backed by a fixed `ExecutorService` thread pool. This allows the application to query the collaborators for dozens of repositories simultaneously without causing an N+1 performance bottleneck.
3. **Thread-Safe Aggregation (Gather):** Wait for all asynchronous threads to complete, aggregating the results into a thread-safe `ConcurrentHashMap` mapping Users to their respective Repository access levels.

## Assumptions Made

* **Authentication:** The GitHub Personal Access Token (PAT) used to run the application must have the `repo` and `read:org` scopes. Without Admin or Owner privileges for the target organization, the GitHub API restricts visibility into repository collaborators.
* **Pagination:** For the scope of this implementation, the `per_page=100` parameter is utilized to fetch up to 100 repositories and 100 collaborators per repository. In a fully production-ready scenario scaling to thousands of repos, `Link` header parsing would be implemented to iterate through pagination.
* **Fault Tolerance:** If the API fails to fetch collaborators for a *single* repository (e.g., due to a 403 Forbidden or specific repository restriction), it catches the error and gracefully omits that repository rather than failing the entire batch report.

## Prerequisites

* **Java 21**
* **Maven**
* A valid **GitHub Personal Access Token (PAT)**

## Configuration & Authentication

For security reasons, the application does not hardcode API tokens. You must configure your GitHub PAT as an environment variable before running the application.

```bash
DOS
set GITHUB_TOKEN=ghp_your_personal_access_token_here
```

### How to Run the Project
Clone the repository:

```Bash
git clone [https://github.com/nawab-noddy/github-report.git](https://github.com/nawab-noddy/github-report.git)
````
```bash
cd github-report
```
Build the project using Maven:

```Bash
mvn clean install
```
Start the Spring Boot application:

```Bash
mvn spring-boot:run
The server will start on http://localhost:8080.
```

API Usage
Endpoint
```bash
GET /api/v1/github/orgs/{organization_name}/access-report
```

Example Request
```Bash
curl -X GET http://localhost:8080/api/v1/github/orgs/spring-projects/access-report
```
Example Response (JSON)
```JSON
{
  "organization": "spring-projects",
  "totalUsers": 2,
  "userAccessMap": {
    "alice-dev": [
      {
        "repository": "spring-boot",
        "permissionLevel": "admin"
      },
      {
        "repository": "spring-framework",
        "permissionLevel": "write"
      }
    ],
    "bob-coder": [
      {
        "repository": "spring-security",
        "permissionLevel": "read"
      }
    ]
  }
}
```