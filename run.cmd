@echo off
rem Build and start the admin web application on http://127.0.0.1:8080
rem   run.cmd           keep existing data (sample data is loaded on the first start)
rem   run.cmd --reset   delete data\nonprofit.dat and data\outbox.txt and reload the sample data
cd /d "%~dp0"
call "%~dp0build.cmd" || exit /b 1
"%JDK_BIN%\java" -Dfile.encoding=UTF-8 -cp out\classes nonprofit.Main %*
