@echo off
rem Sets JDK_BIN to the bin folder of a JDK 17 or newer, so the scripts do not depend on the
rem "java" found on PATH (on some machines that is a broken Oracle javapath shortcut).
rem Order: JAVA_HOME, then the usual install folders (newest last wins), then javac on PATH.
set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if not defined JDK_BIN for /d %%D in ("%ProgramFiles%\Java\jdk-*" "%ProgramFiles%\Eclipse Adoptium\jdk-*" "%ProgramFiles%\Microsoft\jdk-*" "%ProgramFiles%\Zulu\zulu-*" "%ProgramFiles%\Amazon Corretto\jdk*") do if exist "%%~D\bin\javac.exe" set "JDK_BIN=%%~D\bin"
if not defined JDK_BIN for /f "delims=" %%J in ('where javac 2^>nul') do if not defined JDK_BIN set "JDK_BIN=%%~dpJ."
if not defined JDK_BIN (
  echo No JDK found. Install JDK 17 or newer, or set JAVA_HOME to its folder.
  exit /b 1
)
exit /b 0
