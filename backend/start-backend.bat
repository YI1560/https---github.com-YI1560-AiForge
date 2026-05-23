@echo off
REM Start backend with a specific JDK for this session
set "JAVA_HOME=E:\Tools\jdk-17.0.18_windows-x64_bin\jdk-17.0.18"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d %~dp0
mvn spring-boot:run
