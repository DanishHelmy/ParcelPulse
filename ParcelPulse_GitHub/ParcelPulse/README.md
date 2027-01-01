# ParcelPulse
Courier & Logistics Package Tracking System (CCS3104), built with Java, JavaFX and JDBC on Oracle.

## Requirements
- JDK 21
- JavaFX SDK 21
- Oracle Database XE (12c or later)
- Oracle JDBC driver `ojdbc17.jar`

## Setup
1. In SQL Developer, open `database/schema.sql` and run it once with F5 on a database without these tables.
2. Set your database URL, username and password in `src/com/logistics/database/DatabaseConnection.java`.
3. Import the project into Eclipse. In Build Path, replace the JavaFX and `ojdbc17.jar` paths with your own.
4. Run `com.logistics.Main`. If JavaFX is not found, add these VM arguments:
   `--module-path "<javafx-sdk>/lib" --add-modules javafx.controls`

## Demo accounts
| Role | Username | Password |
|---|---|---|
| Customer | customer01 | Customer@123 |
| Staff | staff01 | Staff@123 |
| Admin | admin01 | Admin@123 |
