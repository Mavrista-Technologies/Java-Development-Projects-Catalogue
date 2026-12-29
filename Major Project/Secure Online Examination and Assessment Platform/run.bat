@echo off
setlocal
title Secure Online Examination and Assessment Platform (Port 6017)
set "JAVA_HOME=C:\Program Files\Java\jdk-23"
if exist "%JAVA_HOME%\bin\javac.exe" (
  set "JAVAC=%JAVA_HOME%\bin\javac.exe"
  set "JAVA=%JAVA_HOME%\bin\java.exe"
) else (
  set "JAVAC=javac"
  set "JAVA=java"
)
if not exist out mkdir out
"%JAVAC%" -d out src\main\java\com\mavrista\secureexam\*.java
if errorlevel 1 (
  echo Compilation failed!
  pause
  exit /b 1
)
start "" "http://127.0.0.1:6017"
"%JAVA%" -cp out com.mavrista.secureexam.App 6017
