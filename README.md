# Library Management System (Java WAR)

A practice web application built with Java 21, Maven, Jakarta Servlets, JSP, HTML and CSS.
It uses in-memory Java collections only. **There is no database.**

## Requirements
- JDK 21
- Maven 3.9+
- Apache Tomcat 10.1+ (Jakarta Servlet 6 compatible)
- Eclipse IDE (optional)

## Run from Eclipse
1. Import the folder using **File > Import > Existing Maven Projects**.
2. Wait for Maven dependencies to download.
3. Right-click the project > **Run As > Maven build...** and enter `clean package`.
4. Find the WAR at `target/library-management-system.war`.
5. Add that WAR to a Tomcat 10.1 server in Eclipse, or copy it to Tomcat's `webapps` folder.
6. Start Tomcat and open `http://localhost:8080/library-management-system/`.

## Run from a terminal
```bash
mvn clean test
mvn clean package
```
Deploy `target/library-management-system.war` to Tomcat 10.1+.

## Features
- Dashboard and library details
- 24 sample books in multiple material categories
- Search and category filter
- Add, edit and delete books
- Add and view borrowers
- Issue and return books
- Due dates and issue status
- Basic server-side validation

## Important: how data is stored
`LibraryStore` holds data in Java `ArrayList` collections. Data is shared while the web application is running, but it is **reset when Tomcat/application restarts**. This is intentional for this no-database practice project. It is not designed for production or multi-server use.

## Main project structure
```text
library-management-system/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/practice/library/
    │   │   ├── model/Book.java
    │   │   ├── model/Borrower.java
    │   │   ├── model/IssueRecord.java
    │   │   ├── service/LibraryStore.java
    │   │   └── web/LibraryServlet.java
    │   └── webapp/
    │       ├── index.jsp
    │       ├── WEB-INF/views/library.jsp
    │       └── assets/style.css
    └── test/java/com/practice/library/service/LibraryStoreTest.java
```

## Suggested practice sequence
1. Read the model classes.
2. Understand how `LibraryStore` manages books and borrowers.
3. Follow `LibraryServlet` to see how HTTP requests call Java methods.
4. Study `library.jsp` to understand how server-side data is displayed.
5. Run the JUnit tests.
6. Add your own features, then rebuild the WAR.

## Notes
- Tomcat 10.1 uses `jakarta.servlet.*`; do not use old `javax.servlet.*` imports.
- This project uses JSP with standard expression language and does not require a database or ORM.
