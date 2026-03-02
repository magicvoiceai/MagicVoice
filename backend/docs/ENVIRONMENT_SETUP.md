# Backend Environment Configuration Guide

## Overview
The Smart-Serve backend supports two environment profiles: **dev** (development) and **prd** (production).

## Technology Stack
- **Framework**: Spring Boot 3.2.0
- **Persistence Layer**: MyBatis 3.0.3
- **Connection Pool**: Alibaba Druid 1.2.20
- **Database**: MySQL 8.0+
- **Language**: Java 17

## Environment Profiles

### Development (dev)
- **Database**: MySQL (localhost:3306)
- **SSL**: Disabled (useSSL=false)
- **MyBatis Logging**: Enabled (StdOut)
- **Druid Monitoring**: Enabled (accessible at `/druid/*`)
- **Connection Pool Settings**:
  - Initial Size: 5
  - Max Active: 20
  - Min Idle: 5
  - Max Wait: 60s
- **Port**: 8080

### Production (prd)
- **Database**: MySQL (localhost:3306)
- **SSL**: Enabled (useSSL=true)
- **MyBatis Logging**: Disabled (NoLoggingImpl)
- **Druid Monitoring**: Disabled (security)
- **Connection Pool Settings**:
  - Initial Size: 10
  - Max Active: 100
  - Min Idle: 10
  - Max Wait: 60s
- **Port**: 8080

## Database Setup

### Prerequisites
1. Install MySQL 8.0 or higher
2. Ensure MySQL service is running
3. Create database using schema script

### Creating Database
Run the schema script located in the project root:

```bash
# From project root directory
mysql -u root -p < Databases/schema.sql
```

This will:
- Create database `smart_serve_db`
- Create all required tables
- Set up indexes and foreign keys

### Database Credentials
Default configuration uses:
- **Username**: root
- **Password**: (empty)

To use different credentials, update the respective `application-{env}.properties` file:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## MyBatis Configuration

### Mapper XML Location
MyBatis mapper XML files should be placed in:
```
backend/src/main/resources/mapper/*.xml
```

### Entity Package
Entity classes should be in:
```
com.smart.serve.entity
```

### Configuration Features
- **Map Underscore to CamelCase**: Enabled (auto-convert database column names to Java camelCase)
- **Mapper Locations**: `classpath:mapper/*.xml`
- **Type Aliases Package**: `com.smart.serve.entity`

## Druid Connection Pool

### Features
- Connection pooling and management
- SQL monitoring and statistics
- Real-time database performance monitoring
- SQL injection prevention
- Slow SQL detection

### Druid Monitoring (Development Only)
Access Druid monitor at: `http://localhost:8080/druid`

Features available:
- Data source monitoring
- SQL statistics
- Slow SQL analysis
- Session management
- Web application statistics

**Note**: Disabled in production for security reasons.

## How to Switch Environments

### Method 1: Using Environment Variable
```bash
# Linux/Mac
export SPRING_PROFILE=prd
./start.sh backend

# Windows
set SPRING_PROFILE=prd
start
```

### Method 2: Modifying application.properties
Edit `backend/src/main/resources/application.properties`:
```properties
spring.profiles.active=dev  # Change to 'prd' for production
```

### Method 3: Command Line Argument
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=prd
```

### Method 4: JAR File with Profile
```bash
java -jar target/smart-serve-backend.jar --spring.profiles.active=prd
```

## Configuration Files
- `application.properties` - Main configuration (sets active profile)
- `application-dev.properties` - Development settings with MyBatis & Druid
- `application-prd.properties` - Production settings with MyBatis & Druid

## Project Structure
```
backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/smart/serve/
│   │   │       ├── entity/        # Entity classes
│   │   │       ├── mapper/        # MyBatis Mapper interfaces
│   │   │       ├── service/        # Service layer
│   │   │       ├── controller/    # REST controllers
│   │   │       └── dto/           # Data Transfer Objects
│   │   └── resources/
│   │       ├── mapper/           # MyBatis XML mapper files
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       └── application-prd.properties
└── pom.xml
```

## Production Deployment Notes

1. **Database**: Ensure MySQL is properly configured and secured
2. **SSL**: Enable SSL for production database connections
3. **Credentials**: Use strong database passwords
4. **Google OAuth**: Update `google.client-id` with production credentials
5. **Druid Monitoring**: Disabled for security
6. **Connection Pooling**: Optimize based on your server resources
7. **MyBatis Logging**: Disabled for performance

## Troubleshooting

### Database Connection Failed
1. Verify MySQL is running: `systemctl status mysql`
2. Check database exists: `SHOW DATABASES;` in MySQL console
3. Verify credentials in `application-{env}.properties`
4. Check firewall settings if MySQL is on remote host

### MyBatis Mapper Not Found
1. Ensure mapper XML files are in `src/main/resources/mapper/`
2. Verify `mybatis.mapper-locations` configuration
3. Check XML file naming matches interface naming convention

### Druid Connection Pool Issues
1. Check connection pool settings in configuration
2. Monitor Druid statistics at `/druid` (dev only)
3. Verify database connection settings
4. Check if maximum connections are reached

### SQL Execution Errors
1. Enable MyBatis logging to see actual SQL
2. Check Druid slow SQL log
3. Verify table schema matches entity mappings
4. Ensure foreign key constraints are satisfied

## Current Active Profile
By default, the application uses the **dev** profile.