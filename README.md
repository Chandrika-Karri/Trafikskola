# Trafikskola Backend (Spring Boot)

This is the backend part of my Trafikskola pet project.  
I built this project to practice backend development using Java and Spring Boot.

The backend is responsible for handling API requests and communicating with a MySQL database.  
It is designed to be used by a frontend application (web or mobile).

---

## What this project does

This backend provides REST APIs for a Trafikskola system.  
It includes controllers and basic backend logic and stores data in a MySQL database.

The project was tested locally and focuses on learning backend structure, API design, and database integration.

---

## Tech Stack

- **Java**  
- **Spring Boot**  
- **Spring Web (REST APIs)**  
- **MySQL**  
- **Maven**  

---

## Features

- REST API using Spring Boot  
- Controllers for handling HTTP requests  
- MySQL database integration  
- Local development and testing  
- Basic project structure following Spring Boot conventions  

---

## Project Structure (simplified)

src/

├── main/

│ ├── java/ # Controllers and backend logic

│ └── resources/ # application.properties

├── test/ # Tests 

pom.xml # Maven configuration


---

## How to run the project locally

### Prerequisites
Make sure you have:
- Java (JDK 8 or higher)
- Maven
- MySQL installed and running

### Steps

**1. Clone the repository:**
```bash
git clone https://github.com/Chandrika-Karri/trafikskola-be.git
```
**Create a MySQL database for the project.**
Update database credentials in:

**src/main/resources/application.properties**

**2. Run the application:**

- mvn spring-boot:run

**3.The backend will start on:**

- http://localhost:8080

You can test the APIs using Postman or a browser.

**4.What I learned**

- While working on this project, I learned:
- How to build REST APIs using Spring Boot
- How controllers work in a backend application
- How to connect a Spring Boot app to a MySQL database
- How to run and test a backend locally
- How to structure a backend project properly
