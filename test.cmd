@echo off
rem Build the application, compile the JUnit tests and run them (JUnit 3.8.1 from lib\).
cd /d "%~dp0"
call "%~dp0build.cmd" || exit /b 1
if exist out\test-classes rmdir /s /q out\test-classes
mkdir out\test-classes
"%JDK_BIN%\javac" -encoding UTF-8 --release 17 -cp out\classes;lib\junit-3.8.1.jar -sourcepath src\test\java -d out\test-classes src\test\java\nonprofit\AllTests.java
if errorlevel 1 exit /b 1
"%JDK_BIN%\java" -Dfile.encoding=UTF-8 -cp out\classes;out\test-classes;lib\junit-3.8.1.jar junit.textui.TestRunner nonprofit.AllTests
