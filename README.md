# Library Management System

## Description
This is a Library Management System project developed to manage books, members, and transactions like issuing and returning books.

## Features
- Add, edit, and delete books with genre classification
- Issue and return books with automatic due date (14 days)
- Fine calculation for overdue books (₹5 per day)
- Add, edit, and delete members
- Search books by title, author, or genre
- Filter books by author or genre
- Transaction log — full borrowing history (who took which book, when, and when returned)
- Filter transaction logs by book or member

## Tech Stack
- Java 17 + Spring Boot 4
- MySQL 8 (via Docker)
- JPA / Hibernate
- Vanilla HTML, CSS, JavaScript (frontend)
- Docker & Docker Compose

## How to Run

### Prerequisites
- Docker Desktop installed and running
- JDK 17 installed

### Steps
```bash
# 1. Build the JAR locally
./gradlew bootJar -x test

# 2. Start the app with Docker Compose
docker-compose up --build
```

Open your browser at: **http://localhost:8080**
