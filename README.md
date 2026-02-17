# Train Booking System (Backend)

## Project Overview
This is a backend Train Booking system developed using Java.  
Currently, the project uses local JSON files to store user and train data instead of a database.  
The Main class is used for routing and controlling the application execution flow.

## Current Implementation
- User signup and login functionality using local JSON storage
- Train data management using local JSON files
- Train search functionality by source and destination
- Seat availability checking and seat booking functionality
- Ticket cancellation functionality with seat release
- Booking history retrieval functionality for users
- Business logic implemented in the service layer
- JSON read/write operations handled using utility classes
- Application routing and execution handled via Main class

## Technologies Used
- Java
- Gradle
- JSON File Storage
- Object-Oriented Programming (OOP)

## Project Structure
- entities → Model classes such as User, Train, Ticket
- service → Business logic implementation
- util → Utility helper classes
- data → Local JSON data files
- main → Application entry point

## Future Enhancements
- Database integration (PostgreSQL / MongoDB)
- Spring Boot REST controller implementation
- Secure authentication using JWT
- Payment gateway integration
- Notification service integration
- Admin dashboard for train management
- Deployment on cloud platforms (AWS / Azure / GCP)
