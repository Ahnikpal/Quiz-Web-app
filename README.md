# Quiz Management System

A comprehensive Java-based quiz management application with JDBC and MySQL integration. This system provides a complete solution for creating, managing, and taking interactive quizzes through a console-based interface.

## 🎯 Features

### User Management
- **User Registration**: Create new user accounts with validation
- **User Authentication**: Secure login system with credential verification
- **Profile Management**: Update user information and change passwords
- **Session Management**: Maintain user sessions throughout the application

### Quiz Management
- **Quiz Creation**: Create custom quizzes with metadata (title, description, difficulty, time limits)
- **Question Management**: Add multiple-choice questions with explanations and point values
- **Quiz Administration**: View, edit, and delete quizzes (for creators)
- **Quiz Discovery**: Browse and search available quizzes

### Interactive Quiz Taking
- **Real-time Quiz Interface**: Take quizzes with immediate feedback
- **Time Management**: Optional time limits with countdown tracking
- **Progress Tracking**: Visual progress indicators during quiz attempts
- **Answer Review**: Detailed review of answers with explanations

### Results & Analytics
- **Performance Tracking**: Comprehensive result storage and retrieval
- **Statistics Dashboard**: User and quiz statistics with performance metrics
- **Leaderboards**: Ranking system for competitive quiz taking
- **Historical Data**: Complete history of quiz attempts and scores

## 🏗️ Architecture

### Project Structure
```
Quiz-Management/
├── src/
│   ├── Main.java                    # Application entry point
│   ├── DatabaseConnection.java      # Database connectivity
│   ├── models/                      # Data models
│   │   ├── User.java               # User entity
│   │   ├── Quiz.java               # Quiz entity
│   │   ├── Question.java           # Question entity
│   │   └── Result.java             # Result entity
│   ├── dao/                        # Data Access Objects
│   │   ├── UserDAO.java            # User database operations
│   │   ├── QuizDAO.java            # Quiz database operations
│   │   ├── QuestionDAO.java        # Question database operations
│   │   └── ResultDAO.java          # Result database operations
│   ├── services/                   # Business logic layer
│   │   ├── UserService.java        # User business logic
│   │   ├── QuizService.java        # Quiz business logic
│   │   └── ResultService.java      # Result business logic
│   └── utils/                      # Utility classes
│       └── InputHelper.java        # Input validation and formatting
├── lib/                            # External libraries
│   └── mysql-connector-j-9.3.0.jar # MySQL JDBC driver
├── public/                         # Web interface (demonstration)
│   ├── index.html                  # Main web page
│   ├── style.css                   # Styling
│   └── app.js                      # JavaScript functionality
├── database_setup.sql              # Database schema and sample data
└── README.md                       # This file
```

### Design Patterns
- **DAO Pattern**: Separates data access logic from business logic
- **Service Layer Pattern**: Encapsulates business rules and operations
- **Singleton Pattern**: Database connection management
- **MVC Architecture**: Clear separation of concerns

## 🛠️ Technology Stack

- **Java**: Core application development (JDK 8+)
- **JDBC**: Database connectivity and operations
- **MySQL**: Relational database for data persistence
- **Console Interface**: Interactive command-line user interface
- **HTML/CSS/JavaScript**: Web demonstration interface

## 📋 Prerequisites

Before running the application, ensure you have:

1. **Java Development Kit (JDK) 8 or higher**
   - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
   - Verify installation: `java -version`

2. **XAMPP (or MySQL Server)**
   - Download from [XAMPP](https://www.apachefriends.org/download.html)
   - Start MySQL service through XAMPP Control Panel

3. **MySQL JDBC Driver**
   - Download `mysql-connector-j-9.3.0.jar` from [MySQL](https://dev.mysql.com/downloads/connector/j/)
   - Place in the `lib/` directory

## 🚀 Installation & Setup

### Step 1: Database Setup

1. **Start XAMPP MySQL Server**
   ```bash
   # Start XAMPP and ensure MySQL is running
   # Default MySQL runs on localhost:3306
   ```

2. **Create Database and Tables**
   ```bash
   # Open MySQL command line or phpMyAdmin
   # Execute the database_setup.sql script
   mysql -u root -p < database_setup.sql
   ```

   Or using phpMyAdmin:
   - Open http://localhost/phpmyadmin
   - Import `database_setup.sql` file
   - Verify `quizdb` database is created with sample data

### Step 2: Download MySQL Connector

1. **Download JDBC Driver**
   - Visit [MySQL Connector/J Download Page](https://dev.mysql.com/downloads/connector/j/)
   - Download `mysql-connector-j-9.3.0.jar`

2. **Place in lib Directory**
   ```bash
   # Create lib directory if it doesn't exist
   mkdir lib
   
   # Copy the downloaded JAR file
   cp mysql-connector-j-9.3.0.jar lib/
   ```

### Step 3: Compile and Run

1. **Compile the Application**
   ```bash
   # Navigate to project directory
   cd Quiz-Management
   
   # Compile with JDBC driver in classpath
   javac -cp "lib/mysql-connector-j-9.3.0.jar;src" src/Main.java
   ```

2. **Run the Application**
   ```bash
   # Run with JDBC driver in classpath
   java -cp "lib/mysql-connector-j-9.3.0.jar;src" Main
   ```

   **For Linux/Mac:**
   ```bash
   # Use colon (:) instead of semicolon (;)
   javac -cp "lib/mysql-connector-j-9.3.0.jar:src" src/Main.java
   java -cp "lib/mysql-connector-j-9.3.0.jar:src" Main
   ```

## 🎮 Usage Guide

### First Time Setup

1. **Start the Application**
   - Run the compiled Java application
   - You should see the welcome message and database connection confirmation

2. **Register a New User**
   - Choose option `1` from the main menu
   - Provide username, email, password, and full name
   - Note your User ID for future reference

3. **Login**
   - Choose option `2` from the main menu
   - Enter your username and password

### Creating Quizzes

1. **Access Quiz Creation**
   - Login to your account
   - Choose `Create Quiz` from the main menu

2. **Quiz Setup**
   - Enter quiz title and description
   - Set difficulty level (EASY/MEDIUM/HARD)
   - Set time limit (0 for no limit)

3. **Add Questions**
   - Enter question text
   - Provide four multiple-choice options (A, B, C, D)
   - Specify correct answer
   - Add explanation (optional)
   - Set point value

### Taking Quizzes

1. **Browse Available Quizzes**
   - Choose `Take Quiz` from the logged-in menu
   - View list of available quizzes with details

2. **Start a Quiz**
   - Enter the Quiz ID you want to take
   - Confirm you're ready to start
   - Answer questions one by one

3. **View Results**
   - See immediate results after completion
   - Review answers with explanations
   - Check your performance statistics

### Managing Results

1. **View Your Results**
   - Choose `My Results` from the main menu
   - See all your quiz attempts and scores

2. **View Leaderboards**
   - Check rankings for specific quizzes
   - Compare your performance with others

## 📊 Database Schema

### Tables Overview

1. **users**: User account information
   - `user_id` (Primary Key)
   - `username`, `email`, `password`, `full_name`
   - `created_at`, `last_login`

2. **quizzes**: Quiz metadata
   - `quiz_id` (Primary Key)
   - `title`, `description`, `created_by` (Foreign Key)
   - `time_limit`, `difficulty`, `is_active`
   - `created_at`, `updated_at`

3. **questions**: Quiz questions
   - `question_id` (Primary Key)
   - `quiz_id` (Foreign Key)
   - `question_text`, `option_a`, `option_b`, `option_c`, `option_d`
   - `correct_answer`, `explanation`, `points`

4. **results**: Quiz attempt results
   - `result_id` (Primary Key)
   - `user_id`, `quiz_id` (Foreign Keys)
   - `score`, `correct_answers`, `wrong_answers`, `percentage`
   - `start_time`, `end_time`, `time_taken`, `status`

## 🔧 Configuration

### Database Configuration
Edit `DatabaseConnection.java` to modify database settings:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/quizdb";
private static final String DB_USERNAME = "root";
private static final String DB_PASSWORD = "";
```

### Application Settings
- Default time limits and scoring can be modified in respective service classes
- Input validation rules can be customized in `InputHelper.java`
- Database connection pooling can be implemented for production use

## 🧪 Sample Data

The application includes sample data for testing:

### Sample Users
- **admin** / admin123 (System Administrator)
- **john_doe** / password123 (John Doe)
- **jane_smith** / password123 (Jane Smith)

### Sample Quizzes
1. **Java Basics** (5 questions, Easy, 30 min)
2. **Database Concepts** (5 questions, Medium, 45 min)
3. **Data Structures** (0 questions, Hard, 60 min)
4. **Web Development** (4 questions, Easy, 25 min)

## 🚨 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   ```
   Solution: Ensure XAMPP MySQL is running and database exists
   Check: Connection URL, username, password in DatabaseConnection.java
   ```

2. **ClassNotFoundException: MySQL Driver**
   ```
   Solution: Ensure mysql-connector-j-9.3.0.jar is in lib/ directory
   Check: Classpath includes the JAR file during compilation and execution
   ```

3. **Compilation Errors**
   ```
   Solution: Verify Java version (JDK 8+) and classpath syntax
   Windows: Use semicolon (;) in classpath
   Linux/Mac: Use colon (:) in classpath
   ```

4. **SQL Syntax Errors**
   ```
   Solution: Ensure database_setup.sql was executed successfully
   Check: All tables exist and have proper structure
   ```

### Debug Mode
Enable detailed logging by modifying the database connection class to show SQL queries and connection status.

## 🔒 Security Considerations

### Current Implementation
- Basic password storage (plain text)
- Simple input validation
- No SQL injection protection beyond PreparedStatements

### Production Recommendations
- Implement password hashing (BCrypt, Argon2)
- Add comprehensive input sanitization
- Implement session management with timeouts
- Add role-based access control
- Use connection pooling
- Add audit logging

## 🚀 Future Enhancements

### Planned Features
- **Web Interface**: Full web-based UI using Spring Boot
- **Question Types**: Support for true/false, fill-in-the-blank questions
- **Media Support**: Images and videos in questions
- **Advanced Analytics**: Detailed performance analytics and reporting
- **Export/Import**: Quiz export/import functionality
- **Mobile App**: Android/iOS mobile applications

### Technical Improvements
- **Caching**: Redis integration for improved performance
- **Microservices**: Split into microservices architecture
- **API**: RESTful API for external integrations
- **Real-time**: WebSocket support for live quizzes
- **Cloud**: AWS/Azure deployment support

## 📝 License

This project is created for educational purposes. Feel free to use, modify, and distribute as needed.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📞 Support

For issues and questions:
1. Check the troubleshooting section
2. Review the database setup
3. Verify Java and MySQL installations
4. Check classpath configuration

## 🎉 Acknowledgments

- MySQL for the robust database system
- Oracle for Java development platform
- XAMPP for easy local development environment
- Font Awesome for web interface icons

---

**Happy Quiz Taking! 🎯**
