# Main application microservice

Prerequisites for running service: JDK17+, Maven v3.9.10, PostgreSQL 15+, Tomcat 10, pgAdmin (optional)

Please fill in your database password in the application.properties file: spring.datasource.password  
and make sure the database name is correct: spring.datasource.url

There are 2 ways to start the service:
1. package into .war file  

Run: 
```
mvn clean package
```

Then move the resulting .war file into tomcats webapps/ directory on your system.

Start tomcat by running the following executable from tomcat's bin folder:  
```
./catalina.sh start
```

The service API's can be accessed via the following URL  
http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/gym/swagger-ui/index.html

To stop tomcat run:  
```
./catalina.sh stop
```

2. Run the main method

Access API's via http://127.0.0.1:8080/gym/swagger-ui/index.html

How to test login/logout functionality:
1. Register as a Trainee/Trainer to get password
2. Login by using the /login endpoint and get a token in response header
3. Click "Authorize" button in top right corner of swagger UI. Copy the token there (this will send the token with any request in the header)
4. Click the logout button to remove the token. 

Metrics:
- If packaged to .war http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/gym/actuator/prometheus  
- If main method http://localhost:8080/gym/actuator/prometheus 

Health:
- If packaged to .war http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/gym/actuator/health
- If main method http://localhost:8080/gym/actuator/health 

Refer to the [parent README.md](../README.md) for more information
