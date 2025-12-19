Prerequisites for running service: JDK17+, Maven v3.9.10, PostgreSQL 15+, Tomcat 10, pgAdmin (optional)

Please fill in your database password in the application.properties file: jdbc.password,

and make sure the database name is correct: jdbc.url

To start the service, package into .war file by running:

mvn clean package

Then move the resulting .war file into tomcats webapps/ directory on your system.

Start tomcat by running the following executable from tomcat's bin folder:

./catalina.sh start

The service API's can be accessed via the following URL

http://127.0.0.1:8080/spring-core-0.0.1-SNAPSHOT/swagger-ui/index.html

To stop tomcat run:

./catalina.sh stop


