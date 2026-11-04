@echo off
rem Compile the application into out\classes (JDK 17 or newer, no build tool needed).
rem javac follows every class used by nonprofit.App through -sourcepath.
cd /d "%~dp0"
if exist out\classes rmdir /s /q out\classes
mkdir out\classes
javac -encoding UTF-8 --release 17 -Xlint:all,-serial -sourcepath src\main\java -d out\classes src\main\java\nonprofit\App.java
if errorlevel 1 exit /b 1
echo Build OK: out\classes
