Prerequisites for running service: JDK17+, Maven v3.9.10, PostgreSQL 15+, Tomcat 10, pgAdmin (optional)

Please fill in your database password in the application.properties file: spring.datasource.password

and make sure the database name is correct: spring.datasource.url

There are 2 ways to start the service:

1. package into .war file by running:

mvn clean package

Then move the resulting .war file into tomcats webapps/ directory on your system.

Start tomcat by running the following executable from tomcat's bin folder:

./catalina.sh start

The service API's can be accessed via the following URL

http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/swagger-ui/index.html

To stop tomcat run:

./catalina.sh stop

2. run the main method

Access API's via http://127.0.0.1:8080/swagger-ui/index.html


Metrics 

If packaged to .war http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/actuator/prometheus 

If main method http://localhost:8080/actuator/prometheus 

Health

If packaged to .war http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/actuator/health

If main method http://localhost:8080/actuator/health 
