@REM Licensed to the Apache Software Foundation (ASF)
@echo off
title %0
if "%HOME%"=="" set "HOME=%HOMEDRIVE%%HOMEPATH%"
@setlocal
set ERROR_CODE=0

if not "%JAVA_HOME%"=="" goto OkJHome
echo JAVA_HOME not found. Please set JAVA_HOME.
goto error
:OkJHome
if exist "%JAVA_HOME%\bin\java.exe" goto init
echo JAVA_HOME = "%JAVA_HOME%" is invalid.
goto error

:init
set MAVEN_PROJECTBASEDIR=%CD%
:findBaseDir
IF EXIST "%MAVEN_PROJECTBASEDIR%"\.mvn goto baseDirFound
cd ..
IF "%MAVEN_PROJECTBASEDIR%"=="%CD%" goto baseDirNotFound
set MAVEN_PROJECTBASEDIR=%CD%
goto findBaseDir
:baseDirNotFound
set MAVEN_PROJECTBASEDIR=%CD%
:baseDirFound
cd /d "%EXEC_DIR%" 2>nul || cd /d "%CD%"

set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
set DOWNLOAD_URL="https://repo.maven.apache.org/maven2/io/takari/maven-wrapper/0.5.6/maven-wrapper-0.5.6.jar"

if exist %WRAPPER_JAR% goto run
echo Downloading Maven wrapper...
powershell -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%DOWNLOAD_URL%', '%WRAPPER_JAR%')"

:run
"%JAVA_HOME%\bin\java.exe" -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
if ERRORLEVEL 1 goto error
goto end
:error
set ERROR_CODE=1
:end
@endlocal
exit /B %ERROR_CODE%
