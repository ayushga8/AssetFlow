@REM Maven Wrapper startup batch script
@REM
@REM This script downloads and runs the Maven Wrapper

@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"
set DIST_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"
set MAVEN_HOME="%MAVEN_PROJECTBASEDIR%.mvn\maven"

if not exist %WRAPPER_JAR% (
    echo Downloading Maven Wrapper...
    powershell -Command "Invoke-WebRequest -Uri %WRAPPER_URL% -OutFile %WRAPPER_JAR%"
)

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Downloading Maven...
    set ZIP_FILE="%MAVEN_PROJECTBASEDIR%.mvn\maven.zip"
    powershell -Command "Invoke-WebRequest -Uri %DIST_URL% -OutFile %ZIP_FILE%"
    powershell -Command "Expand-Archive -Path %ZIP_FILE% -DestinationPath '%MAVEN_PROJECTBASEDIR%.mvn' -Force"
    move "%MAVEN_PROJECTBASEDIR%.mvn\apache-maven-3.9.9" "%MAVEN_HOME%"
    del %ZIP_FILE%
)

"%MAVEN_HOME%\bin\mvn.cmd" %*
