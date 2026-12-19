@echo off
rem Compile the application into out\classes (JDK 17 or newer, no build tool needed).
rem javac follows every class used by nonprofit.Main through -sourcepath.
cd /d "%~dp0"
call "%~dp0find-jdk.cmd" || exit /b 1
if exist out\classes rmdir /s /q out\classes
mkdir out\classes
"%JDK_BIN%\javac" -encoding UTF-8 --release 17 -Xlint:all,-serial -sourcepath src\main\java -d out\classes src\main\java\nonprofit\Main.java
if errorlevel 1 exit /b 1
echo Build OK: out\classes
