# InControl - Digital Food Safety Management Platform

A full-featured digital food safety management SaaS platform built with Java 11 + Spring Boot.

## Deploy to Cloud (One Click)

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/shubh0786/InControl)

## Features

- **Task Management** - Daily, weekly, monthly scheduled tasks with reminders and escalations
- **Custom Form Builder** - Drag-and-drop form builder with 12+ field types
- **Temperature Monitoring** - Equipment tracking with temperature logging and alerts
- **Corrective Actions** - Issue tracking with assignment, notification, and resolution workflow
- **Staff Training** - Training modules with interactive quizzes and completion tracking
- **Supplier Management** - Supplier directory with delivery tracking
- **Resource Library** - Digital document storage and management
- **Audit-Ready Reports** - Compliance reports, task reports, temperature reports
- **Live Messaging** - In-app messaging and announcements
- **PIN Signing** - Staff identification for task completion and form submission
- **Multi-Site Support** - Manage multiple venues from one dashboard
- **Role-Based Access** - Admin, Manager, Staff, and Verifier roles

## Tech Stack

- Java 11 (OpenJDK)
- Spring Boot 2.7.18
- Spring Security
- Spring Data JPA / Hibernate
- H2 Database (embedded)
- Thymeleaf + Bootstrap 5
- Chart.js for analytics

## Quick Start

```bash
# Set SSL trust store (required for corporate networks)
set MAVEN_OPTS=-Djavax.net.ssl.trustStore=C:\Users\ssinghz279\Incontrol\custom-cacerts -Djavax.net.ssl.trustStorePassword=changeit

# Run the application
.mvn\maven\bin\mvn.cmd spring-boot:run
```

Then open http://localhost:8080 in your browser.

## Demo Credentials

| Role    | Email                    | Password    | PIN  |
|---------|--------------------------|-------------|------|
| Admin   | admin@incontrol.com      | password123 | 1234 |
| Manager | manager@incontrol.com    | password123 | 5678 |
| Staff   | staff@incontrol.com      | password123 | 9012 |

## Project Structure

```
src/main/java/com/incontrol/
  config/          - Security, Web, Data initialization
  model/           - JPA entities (17 domain models)
  repository/      - Spring Data repositories (21 interfaces)
  service/         - Business logic (13 services)
  controller/      - MVC controllers (12 controllers)
  dto/             - Data transfer objects

src/main/resources/
  templates/       - Thymeleaf HTML pages (42 templates)
  static/css/      - Custom styles
  static/js/       - Application JavaScript
  application.properties
```

## Industries Supported

Cafes, Restaurants, Catering, Bakeries, Bars & Breweries, Hotels, Schools, Childcare, Aged Care, Hospitals, Clubs, Supermarkets, Convenience Stores, Food Trucks, Manufacturing
