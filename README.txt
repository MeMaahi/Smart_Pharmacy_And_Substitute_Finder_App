------------------------------------------------------------------------------------------------------------------
RUNNING PHASE 2
------------------------------------------------------------------------------------------------------------------
COMPILE : javac -d out src/model/*.java src/exception/*.java src/service/*.java src/app/Main.java
RUN : java -cp out app.Main

RUNNING PHASE 3
------------------------------------------------------------------------------------------------------------------
1. Open phase 3 in integrated terminal
2. Type npm start
3.http://localhost:3000/signup.html
4.http://localhost:3000/login.html

------------------------------------------------------------------------------------------------------------------
RUNNING PHASE 4
------------------------------------------------------------------------------------------------------------------
Open the phase 4 folder in integrated new terminal.
Build the project using Maven
Then run:
mvn clean package

Deploy the application to Tomcat
After a successful build, copy the generated WAR file to Tomcat.

Copy-Item ".\target\smart-pharmacy-phase4.war" "C:\apache-tomcat-10.1.61\webapps\smart-pharmacy-phase4.war" -Force

Then restart Tomcat:
& "C:\apache-tomcat-10.1.61\bin\shutdown.bat"
Wait a few seconds, and run:
& "C:\apache-tomcat-10.1.61\bin\startup.bat"

To open the dashboad: 
http://localhost:8080/smart-pharmacy-phase4/dashboard

To open the login page:
http://localhost:8080/smart-pharmacy-phase4/login

To open the sign up:
http://localhost:8080/smart-pharmacy-phase4/signup

To open medicine page:
http://localhost:8080/smart-pharmacy-phase4/medicines


