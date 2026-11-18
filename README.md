# Babylon - Online Book Store

CS 157A (Fall 2026, Sec 06) final project. Sashvatha Anandh, An Hoang, Justin Lai.

A members-only web bookstore. It uses a three-tier architecture:

| Tier | Technology | Where in this repo |
|---|---|---|
| Presentation | JSP + HTML/CSS/JS, Java Servlets on Apache Tomcat 10.1 | `src/main/webapp/`, `com.babylon.web` |
| Application | Java 17, JDBC DAO and service classes (no ORM) | `com.babylon.service`, `com.babylon.dao`, `com.babylon.model` |
| Data | MySQL 8 | `db/*.sql`, connection in `com.babylon.db.Db` |

## Run it locally (macOS)

### 1. Install the tools (one time)

```bash
brew install maven mysql      # Maven also installs a JDK (any JDK 17+ works)
brew services start mysql
java -version && mvn -v       # check that both work
```

You don't need to install Tomcat yourself. Maven downloads Tomcat 10.1 the first time you run the app.

### 2. Create the database and app login (one time)

```bash
mysql -u root < db/00_setup.sql          # add -p if your root user has a password
mysql -u babylon_app -pbabylon_dev_pw babylon < db/01_schema.sql
mysql -u babylon_app -pbabylon_dev_pw babylon < db/02_seed.sql
```

### 3. Point the app at your database (one time)

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

The defaults match `00_setup.sql`. `db.properties` is git-ignored, so a password you change stays on your machine. You can use the environment variables `BABYLON_DB_URL`, `BABYLON_DB_USER` and `BABYLON_DB_PASSWORD` instead.

### 4. Build and run

```bash
mvn clean package cargo:run
```

Then open:

- http://localhost:8080/babylon/ (home page)
- http://localhost:8080/babylon/health (shows the MySQL version, the database name and its tables, read through JDBC)

Stop the server with `Ctrl+C`. After you change code, run the same command again.

### Running on a Tomcat you installed yourself (optional)

`mvn clean package` produces `target/babylon.war`. Copy it into Tomcat's `webapps/` folder. Use Tomcat **10.1** or later; Tomcat 9 uses the old `javax.*` packages and won't run this app.

## Project layout

```
pom.xml                          Maven build: WAR, Java 17, Tomcat via Cargo
db/                              SQL scripts, run in number order (see db/README.md)
src/main/java/com/babylon/
  db/Db.java                     opens JDBC connections (the only place that does)
  web/                           servlets (controllers), e.g. HealthServlet -> /health
  service/                       business logic, transactions
  dao/                           SQL lives here: PreparedStatement + ResultSet
  model/                         plain Java objects for table rows
src/main/resources/
  db.properties.example          template for your local DB login
src/main/webapp/
  index.jsp                      landing page
  WEB-INF/web.xml                app config
  WEB-INF/views/*.jsp            pages rendered by servlets (not directly reachable)
  css/style.css
```

## Conventions

- **SQL is written by hand with JDBC `PreparedStatement`.** Never build SQL by string concatenation with user input; always use `?` placeholders. The course doesn't allow an ORM.
- Every JDBC object goes in a try-with-resources block, so connections always get closed.
- A servlet reads the request, calls a service, then forwards to a JSP in `WEB-INF/views/`. JSPs don't run SQL.
- Passwords are stored as BCrypt hashes (`org.mindrot.jbcrypt.BCrypt`) in `password_hash`, never as plain text.

## Git workflow

Each of us has to submit our own commit history, so commit your own work under your own name.

```bash
git pull                                  # start from the latest main
git checkout -b feature/cart-page         # one branch per task
# ... work, then:
git add -A && git commit -m "Add cart page: list, update quantity, remove"
git push -u origin feature/cart-page      # open a Pull Request on GitHub, merge into main
```

Make sure `git config user.name` and `git config user.email` are set to you before your first commit.

## Deliverables

| Task | Owner | Due |
|---|---|---|
| ER diagram + final schema (BCNF) | All | Nov 9 |
| Repo, Maven/Tomcat skeleton, JDBC connection | An | Nov 9 |
| `CREATE TABLE` script | Justin, Sashvatha | Nov 15 |
| Sample data (15+ rows per table) | Justin, Sashvatha | Nov 15 |
| Search/update/delete/reporting queries | Justin, Sashvatha | Nov 22 |
| DAO + service layer | An | Nov 22 |
| Account + catalog pages | An, Sashvatha | Dec 1 |
| Cart, order, review pages | Justin, An | Dec 1 |
| Integration + testing | All | Dec 3 |
| Report + presentation | All | Dec 6 |
| **Code + report submitted** | Everyone, individually | **Dec 7** |
