@echo off
echo Starting InControl Food Safety Platform...
echo.
set MAVEN_OPTS=-Djavax.net.ssl.trustStore=%~dp0custom-cacerts -Djavax.net.ssl.trustStorePassword=changeit
echo Open http://localhost:8080 in your browser
echo Demo login: admin@incontrol.com / password123
echo.
%~dp0.mvn\maven\bin\mvn.cmd spring-boot:run
