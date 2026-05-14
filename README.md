Thought Management System - Backend Documentation
Project Purpose
This server is the core engine for a specialized platform designed for sharing, managing, and analyzing user-generated insights and thoughts. Unlike a generic retail or social system, this project focuses on content enrichment through AI integration, allowing users to store intellectual contributions and receive automated feedback or categorization based on their input.

Technical Specifications
Core Framework: Spring Boot 3.5.7

Programming Language: Java 17

Security Architecture: Spring Security integrated with JSON Web Token (JWT)

Data Persistence: Spring Data JPA

Database Management: H2 Database (In-Memory)

Object Mapping: MapStruct 1.6.3

Automated Services: Spring Boot Starter Mail

Artificial Intelligence Integration: Spring AI (OpenAI Model Starter)

System Architecture
The application follows a standard layered architecture to ensure separation of concerns and maintainability:

Controller Layer: Defines RESTful API endpoints for client-side communication.

Service Layer: Contains the core business logic, including AI processing and mail services.

Repository Layer: Manages data access operations for user profiles and thought records.

Security Layer: Handles JWT filtering, authentication providers, and authorization configurations.

Model Layer: Defines data entities and transfer objects (DTOs).

Key Functionalities
Secure Authentication: Implementation of a token-based security mechanism for protected resource access.

Data Validation: Utilization of Spring Boot Starter Validation for ensuring data integrity.

AI-Driven Insights: Leveraging OpenAI models to process and enhance user thoughts.

Automated Notifications: Backend support for sending system-generated emails for registration or updates.

Installation and Execution
Prerequisites: Ensure Java 17 and Maven are installed on the local environment.

Configuration: Define the OpenAI API Key and Mail server credentials in the application.properties file.

Build Process: Execute the following command to compile the project and manage dependencies:
mvn clean install

Application Startup: Launch the server using the Spring Boot plugin:
mvn spring-boot:run
