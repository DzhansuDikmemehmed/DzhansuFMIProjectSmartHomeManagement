# Smart Home Device Management System #

Dzhansu Smart Home Device Management System is a user-friendly platform designed to simplify the management, monitoring, and automation of smart home devices. It allows users to control multiple devices, set schedules, and monitor device status in real-time. It provides a RESTful backend built with Java and Spring Boot, a frontend built with Angular, and a PostgreSQL database for persistence. The project is designed to be developer-friendly, easy to run locally, and fully containerized using Docker and Docker Compose.

---
## Technology Stack
### Backend
- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- Swagger / OpenAPI

### Frontend
- Angular
- Node.js & npm

### DevOps & Tooling
- Docker & Docker Compose
---
## Prerequisites
Make sure you have the following installed:
- Java 21
- Maven
- Node.js & npm 👉 https://nodejs.org
- PostgreSQL (local) or Docker
- Docker & Docker Compose 👉 https://www.docker.com
- IntelliJ IDEA (backend) and Visual Studio Code (frontend) recommended
---
  ## Cloning the Repository
  ` git clone https://github.com/deltasource/dzhansu-smart-home-device-management-system.git`
  
---
  ## Running the Application Locally (Without Docker)
  1. Step Database Setup
     You can either use a local PostgreSql installation or run PostgreSQL with Docker:
     
     ``` bash
        docker run \
        -e POSTGRES_USER=postgres \
        -e POSTGRES_PASSWORD=postgres \
        -e POSTGRES_DB=smart_home \
        -p 5432:5432 \
        -d postgres
     ```

2. Step Build Backend
    1. Navigate to the backend directory:
        `cd backend`
    2. Build the backend  
       - Skip tests:
     ` mvn clean package -DskipTests `
       - Run with tests:
     ` mvn clean verify `
    3. Start the backend server:
       `mvn spring-boot:run`
       
       This command starts the backend API server. By default, it will run on http://localhost:8080.
       
3. Step Build and Run frontend
     1. Navigate to the frontend directory:
          `cd frontend`
     2. Install dependencies
        `npm install`

         What this does:
This command downloads all the libraries and packages the frontend application needs to work. Think of it as "installing all the tools the app needs to run." You only need to run this once, unless new packages are added later.
     4. Start the frontend development derver:
         `ng serve`   

          What this does:
          This command starts a local web server that runs your frontend application. It also watches your files for changes. If you edit a file, the app will automatically update in your browser.
The frontend will be available at:
http://localhost:4200

---
## API Documentation (Swagger) 
Once the backend is running, access the Swagger UI at:
http://localhost:8080/swagger-ui/index.html

---
## Docker Support
### Dockerfile Overview

The backend Dockerfile uses a multi-stage build:
1. Builder stage – Compiles the application using Maven
2. Runtime stage – Runs the packaged JAR using a lightweight JDK image
   ``` bash
   FROM maven:3.9.11-eclipse-temurin-21-alpine AS builder
   WORKDIR /app
   COPY pom.xml .
   COPY src ./src
   RUN mvn clean package -DskipTests 

   FROM eclipse-temurin:21-alpine
   WORKDIR /app
   COPY --from=builder /app/target/SmartHomeDeviceManagementSystem-0.0.1-SNAPSHOT.jar app.jar
   EXPOSE 8080
   ENTRYPOINT ["java", "-jar", "app.jar"]
   ```
---

## Build and Run with Docker
From the project root:
1. Build the Docker image:
`docker build -t smart-home-app`

2. Run the container:
`docker run -p 8080:8080 -d smart-home-app`

This will start the backend inside a Docker container, accessible at http://localhost:8080.

---
The Docker Compose setup runs:

Docker Compose starts both backend and PostgreSQL database automatically.
From the project root:
`docker compose up`

  This will:
  - Build the backend image
  - Start PostgreSQL
  - Start the application on port 8080
 
 ----
  ## Testing
  ### Backend Tests
   `mvn test`
   
---
## Acknowledgements
This project uses data from the SPDX License List.
Source: spdx/exceptions
- License: Creative Commons Attribution 3.0 Unported (CC-BY-3.0)
- Copyright: Copyright © SPDX Workgroup a Series of LF Projects, LLC.
Credits
Browser compatibility data provided by caniuse-lite.
Source: caniuse.com
License: Creative Commons Attribution 4.0 International (CC-BY-4.0)
- This project uses caniuse-lite (https://github.com/ben-eb/caniuse-lite) — licensed under CC-BY-4.0 (https://creativecommons.org/licenses/by/4.0/).
