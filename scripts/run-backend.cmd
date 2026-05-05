@echo off
set ROOT=G:\RUOYIBISHE
set JAVA_EXE=C:\Program Files\Java\jdk-17\bin\java.exe

if not exist "%ROOT%\logs" mkdir "%ROOT%\logs"
cd /d "%ROOT%"

"%JAVA_EXE%" -jar "%ROOT%\ruoyi-admin\target\ruoyi-admin.jar" --server.port=8082 >> "%ROOT%\logs\task-backend.out.log" 2>> "%ROOT%\logs\task-backend.err.log"
