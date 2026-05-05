@echo off
set ROOT=G:\RUOYIBISHE

if not exist "%ROOT%\logs" mkdir "%ROOT%\logs"

"D:\Redis\redis-server.exe" "D:\Redis\redis.windows.conf" --stop-writes-on-bgsave-error no --save "" >> "%ROOT%\logs\task-redis.out.log" 2>> "%ROOT%\logs\task-redis.err.log"
