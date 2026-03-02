# Task Log - Force UTC Time

## Date
2026-02-25

## Objective
Enforce UTC time for all time-related data written to the database across the entire application.

## Changes

### 1. Java Application Configuration
- **File**: `src/main/java/com/smart/serve/app/SmartServeApplication.java`
- **Change**: Implemented `InitializingBean` interface and overrode `afterPropertiesSet` method to explicitly set the default JVM `TimeZone` to "UTC".
- **Effect**: Ensures all Java-side date/time generation (e.g., `new Date()`, `LocalDateTime.now()`) uses UTC by default.

### 2. Database Connection Configuration
- **File**: `src/main/resources/application-dev.properties`
- **Change**: Appended `&sessionVariables=time_zone='%2B00:00'` to the JDBC URL.
- **Effect**: Forces the MySQL session to operate in UTC. This ensures that any implicit database defaults (like `DEFAULT CURRENT_TIMESTAMP`) or SQL functions (like `NOW()`) that rely on session timezone resolve to UTC.

### 3. MyBatis Mapper Refactoring
Refactored Mapper XML files to explicitly use `UTC_TIMESTAMP()` instead of `NOW()`, `CURRENT_TIMESTAMP`, or relying on implicit database defaults.

- **`VoiceTaskMapper.xml`**: Replaced `NOW()` with `UTC_TIMESTAMP()` in `insert` and all `update` statements.
- **`UserMapper.xml`**: Replaced `NOW()` with `UTC_TIMESTAMP()` in `insert` and `update` statements.
- **`VoiceModelMapper.xml`**: 
    - Updated `insert` to explicitly include `created_at` and `updated_at` with `UTC_TIMESTAMP()`.
    - Updated `update` to set `updated_at = UTC_TIMESTAMP()`.
- **`ProductMapper.xml`**:
    - Updated `insert` to explicitly include `created_at` and `updated_at` with `UTC_TIMESTAMP()`.
    - Updated `update` to explicitly set `updated_at = UTC_TIMESTAMP()`.
- **`OrderMapper.xml`**:
    - Updated `insert` to explicitly include `created_at` and `updated_at` with `UTC_TIMESTAMP()`.
    - Updated all `update` statements to explicitly set `updated_at = UTC_TIMESTAMP()`.
- **`UserAssetMapper.xml`**:
    - Updated `insert` to explicitly include `created_at` and `updated_at` with `UTC_TIMESTAMP()`.

## Verification
- Java-generated timestamps will be UTC due to the global `TimeZone` setting.
- Database-generated timestamps (via SQL functions or defaults) will be UTC due to the session variable setting.
- Explicit SQL usage of `UTC_TIMESTAMP()` in Mappers guarantees UTC regardless of other configurations.
