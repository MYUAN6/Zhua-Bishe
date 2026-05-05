@echo off
set ROOT=G:\RUOYIBISHE
set BROWSER=none

if not exist "%ROOT%\logs" mkdir "%ROOT%\logs"

cd /d "%ROOT%\ruoyi-ui"
npm.cmd run dev >> "%ROOT%\logs\task-frontend.out.log" 2>> "%ROOT%\logs\task-frontend.err.log"
