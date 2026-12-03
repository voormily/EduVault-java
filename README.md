# EduVault (Java)

Jakarta Servlets + JDBC on Tomcat 10.1, MySQL 8, Java 21.

## Setup
1. Create the `eduvault` database and user in MySQL.
2. Load the tables: `mysql -u eduvault -p eduvault -e "source db/schema.sql"`
3. Set `DB_PASSWORD` (optionally `DB_URL`, `DB_USER`) in Tomcat's environment.
4. Build: `mvn clean package`
5. Copy `target/eduvault.war` into Tomcat's `webapps` folder and start Tomcat.
6. Open http://localhost:8080/eduvault/health
