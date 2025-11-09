# Mutual Fund Manager

A comprehensive Spring Boot application for managing mutual fund investments, user portfolios, and transactions.

## Features

- **User Management**: User registration, authentication, and admin role management
- **Mutual Fund Management**: Create, update, and manage mutual funds with NAV tracking
- **Holdings & Transactions**: Buy/sell mutual fund units with automatic portfolio tracking
- **Portfolio Summary**: View investment performance, profit/loss, and portfolio analytics
- **Transaction History**: Complete audit trail of all buy/sell transactions
- **NAV History**: Track historical NAV values for each mutual fund

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.5.7
- **Database**: PostgreSQL (production), H2 (testing)
- **Security**: Spring Security with BCrypt password encoding
- **API Documentation**: OpenAPI 3.0 (Swagger)
- **Build Tool**: Gradle 8.14.3
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Code Quality**: Spotless (Google Java Format)
- **Coverage**: JaCoCo (93% code coverage)

## Prerequisites

- Java 21 or higher
- PostgreSQL 14 or higher
- Gradle 8.14.3 or higher (or use included Gradle wrapper)

## Database Setup

1. Install PostgreSQL if not already installed
2. Create a database for the application:
   ```sql
   CREATE DATABASE mutual_fund_manager;
   ```
3. Update database credentials in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/mutual_fund_manager
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

## Installation & Setup

1. **Clone the repository**:
   ```bash
   git clone https://github.com/vignesmuruges/MutualFundManager.git
   cd MutualFundManager
   ```

2. **Build the application**:
   ```bash
   ./gradlew clean build
   ```

3. **Run database migrations**:
   Flyway migrations will automatically run on application startup, creating all necessary tables.

## Running the Application

### Using Gradle
```bash
./gradlew bootRun
```

### Using Java
```bash
./gradlew bootJar
java -jar build/libs/MutualFundManager-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## API Documentation

Once the application is running, access the Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

API documentation is also available in OpenAPI 3.0 format at:
```
http://localhost:8080/v3/api-docs
```

## Testing

### Run all tests
```bash
./gradlew test
```

### Run tests with coverage report
```bash
./gradlew test jacocoTestReport
```

Coverage report will be available at: `build/reports/jacoco/test/html/index.html`

### Test Statistics
- **Total Tests**: 90
  - Unit Tests: 70
  - Integration Tests: 20
- **Code Coverage**: 93%
- **All tests passing**: ✅

## Code Quality

### Format code
```bash
./gradlew spotlessApply
```

### Check code formatting
```bash
./gradlew spotlessCheck
```

## Project Structure

```
src/
├── main/
│   ├── java/com/assessment/mutualfundmanager/
│   │   ├── MutualFundManagerApplication.java
│   │   ├── exception/           # Global exception handling
│   │   ├── holdings/            # Holdings management
│   │   │   ├── Holding.java
│   │   │   ├── HoldingController.java
│   │   │   ├── HoldingService.java
│   │   │   ├── HoldingRepository.java
│   │   │   ├── Transaction.java
│   │   │   ├── TransactionRepository.java
│   │   │   └── dto/             # Holdings DTOs
│   │   ├── mutualfund/          # Mutual fund management
│   │   │   ├── MutualFund.java
│   │   │   ├── MutualFundController.java
│   │   │   ├── MutualFundService.java
│   │   │   ├── MutualFundRepository.java
│   │   │   ├── MutualFundNavHistory.java
│   │   │   ├── MutualFundNavHistoryRepository.java
│   │   │   └── dto/             # Mutual fund DTOs
│   │   ├── openapi/             # OpenAPI configuration
│   │   ├── security/            # Security configuration
│   │   └── user/                # User management
│   │       ├── User.java
│   │       ├── UserController.java
│   │       ├── UserService.java
│   │       ├── UserRepository.java
│   │       └── dto/             # User DTOs
│   └── resources/
│       ├── application.properties
│       └── db/migration/        # Flyway migrations
└── test/
    ├── java/                    # Unit and integration tests
    └── resources/
        ├── application.properties
        └── test-data.sql        # Test data for H2 database
```

## API Endpoints

### User Management
- `POST /api/user/register` - Register a new user
- `GET /api/user/all` - Get all users (Admin only)
- `GET /api/user/{username}` - Get user by username (Admin only)
- `DELETE /api/user/{username}` - Deactivate user (Admin only)
- `POST /api/user/add-as-admin/{username}` - Grant admin privileges (Admin only)

### Mutual Fund Management
- `POST /api/mutual-fund` - Create mutual fund (Admin only)
- `GET /api/mutual-fund` - Get all active mutual funds
- `GET /api/mutual-fund/{fundId}` - Get mutual fund by ID
- `PUT /api/mutual-fund/nav-update` - Bulk update NAV values (Admin only)
- `DELETE /api/mutual-fund/{fundId}` - Deactivate mutual fund (Admin only)
- `GET /api/mutual-fund/{fundId}/nav-history` - Get NAV history
- `GET /api/mutual-fund/{fundId}/nav-history/date-range` - Get NAV history by date range

### Holdings & Transactions
- `POST /api/holdings/buy` - Buy mutual fund units
- `POST /api/holdings/sell` - Sell mutual fund units
- `GET /api/holdings` - Get user's holdings
- `GET /api/holdings/portfolio` - Get portfolio summary
- `GET /api/holdings/transactions` - Get user's transactions
- `GET /api/holdings/transactions/{fundId}` - Get transactions by fund

## Security

- **Authentication**: HTTP Basic Authentication
- **Password Encryption**: BCrypt with strength 10
- **Password Requirements**:
  - Minimum 8 characters
  - At least one special character (@, #, $, %)
- **Role-Based Access Control**:
  - `USER`: Can manage their own holdings and view mutual funds
  - `ADMIN`: Full access to user and mutual fund management

## Default Test Credentials

For testing purposes, you can use these credentials from `test-data.sql`:
- **Regular User**: username: `testuser`, password: `password`
- **Admin User**: username: `adminuser`, password: `password`
- **Holding User**: username: `holdinguser`, password: `password`

## Environment Configuration

### Development
Uses `application.properties` with PostgreSQL database.

### Testing
Uses `src/test/resources/application.properties` with H2 in-memory database.

## Key Features Implementation

### NAV Management
- Automatic NAV history tracking
- Bulk NAV updates for multiple funds
- Date-range NAV queries

### Portfolio Tracking
- Real-time portfolio valuation
- Profit/loss calculation (realized and unrealized)
- Average purchase price calculation
- Return percentage computation

### Transaction Management
- Complete audit trail
- Buy/sell transaction types
- Transaction history by fund or user

## Build & Deployment

### Create production JAR
```bash
./gradlew bootJar
```

The JAR file will be created at: `build/libs/MutualFundManager-0.0.1-SNAPSHOT.jar`

### Environment Variables
Set these environment variables for production deployment:
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/mutual_fund_manager
export SPRING_DATASOURCE_USERNAME=your_username
export SPRING_DATASOURCE_PASSWORD=your_password
```


## Contact

**Developer**: Vignesh Murugesan  
**Repository**: https://github.com/vignesmuruges/MutualFundManager
