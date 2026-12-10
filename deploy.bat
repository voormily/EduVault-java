@echo off
cd /d "%~dp0"
set "CATALINA_HOME=C:\apache-tomcat-10.1.62"

call mvn clean package
if errorlevel 1 (
    echo Build failed. Tomcat was not touched.
    exit /b 1
)

call "%CATALINA_HOME%\bin\shutdown.bat"
timeout /t 5 /nobreak >nul

if exist "%CATALINA_HOME%\webapps\eduvault" rmdir /s /q "%CATALINA_HOME%\webapps\eduvault"
if exist "%CATALINA_HOME%\work\Catalina\localhost\eduvault" rmdir /s /q "%CATALINA_HOME%\work\Catalina\localhost\eduvault"
copy /y target\eduvault.war "%CATALINA_HOME%\webapps\"
if errorlevel 1 exit /b 1

call "%CATALINA_HOME%\bin\startup.bat"
echo Open http://localhost:8080/eduvault/login