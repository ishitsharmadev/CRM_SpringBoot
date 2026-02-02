CRM - Customer Relationship Management

This is a Customer Relationship Management (CRM) project created by Ishit Sharma.

Summary
- Full-stack CRM application with backend APIs (Spring Boot) and a frontend UI (React + Vite).
- Core features: customer management, interaction tracking, authentication, and basic analytics.

Tech stack
- Backend: Java, Spring Boot, Spring Security, JWT
- Frontend: React, Vite
- Build: Maven for backend, npm/yarn for frontend

How to run
1. Backend
   - Navigate to the backend folder and run:
     mvnw spring-boot:run
   - Or build and run the jar:
     mvnw package
     java -jar target/*.jar

2. Frontend
   - Navigate to CRM_Frontend/CRM_Frontend/ui and run:
     npm install
     npm run dev

Notes
- Configure application.properties for database and JWT settings before running the backend.
- The repository contains `CRM/` (backend) and `CRM_Frontend/` (frontend) directories.

Author
- Created by Ishit Sharma.
