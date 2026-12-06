# Employee Management System (EMS)

A two-phase full-stack Java project built to master Core Java, JDBC, Servlets/JSP, MySQL, and Spring Boot / JPA / Hibernate.

## Repository Structure

- [`ems-servlet-jsp/`](ems-servlet-jsp) — **Phase 1**: Java 17+, Maven WAR, Apache Tomcat 10.1 (`jakarta.servlet.*`), JSP + JSTL, MySQL 8, HikariCP, jBCrypt, SLF4J + Logback, jQuery + AJAX.
- [`ems-spring-boot/`](ems-spring-boot) — **Phase 2**: Spring Boot 3, Spring Web, Spring Data JPA, Hibernate, MySQL 8 REST APIs.
- [`core-java-practice/`](core-java-practice) — **Core Java Practice Pack**: OOPs, Collections (`List`, `Set`, `Map`), Exceptions, String immutability, Arrays, Threads, File Read/Write, and interview logic (Palindrome, Sorting, Missing Number) with JUnit 5 tests.

## Quick Start

### 1. Database Setup (MySQL 8)
Run the scripts in `ems-servlet-jsp/sql/` in order:
1. `01_schema.sql`
2. `02_alter_migrations.sql`
3. `03_functions_procedures.sql`
4. `04_seed_data.sql`

Default demo credentials (seeded with BCrypt hashes):
- **Admin**: `admin` / `admin123`
- **User**: `user` / `user123`

### 2. Core Java Practice Tests
```bash
cd core-java-practice
mvn test
```

### 3. Build Phase 1 (Servlet + JSP)
Update `ems-servlet-jsp/src/main/resources/db.properties` with your MySQL username/password, then:
```bash
cd ems-servlet-jsp
mvn clean package
```
Deploy `target/ems-servlet-jsp.war` to **Apache Tomcat 10.1** (context path `/ems` or `/ems-servlet-jsp`).

### 4. Build Phase 2 (Spring Boot)
Update `ems-spring-boot/src/main/resources/application.properties` with your MySQL username/password, then:
```bash
cd ems-spring-boot
mvn spring-boot:run
```
