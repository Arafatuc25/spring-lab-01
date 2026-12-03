@echo off
setlocal
pushd "%~dp0.." || exit /b 1
if not exist docs mkdir docs
where oha >nul 2>&1 || (echo oha is missing from PATH. & exit /b 1)
call :measure "/slow" webflux-delay || exit /b 1
call :measure "/blocking" webflux-blocking || exit /b 1
call :measure "/blocking?offload=true" webflux-elastic || exit /b 1
echo Results saved in docs.
popd
exit /b 0

:measure
set "url=http://127.0.0.1:8081%~1"
echo Checking %~2
curl.exe --fail --silent --show-error "%url%" || exit /b 1
echo.
oha --no-tui -n 500 -c 50 "%url%" >nul || exit /b 1
oha --no-tui -n 2000 -c 200 "%url%" >"docs\%~2.txt" || exit /b 1
type "docs\%~2.txt"
exit /b 0
