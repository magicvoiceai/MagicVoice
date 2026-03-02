@echo off
REM Smart Serve Project Startup Script for Windows

setlocal

echo Starting Smart Serve Project...
echo =================================

if "%1"=="frontend" (
    call:start_frontend
    goto:eof
)

if "%1"=="backend" (
    call:start_backend
    goto:eof
)

if "%1"=="llm" (
    call:start_llm
    goto:eof
)

if "%1"=="all" (
    call:start_frontend
    timeout /t 5 /nobreak >nul
    call:start_backend
    timeout /t 5 /nobreak >nul
    call:start_llm
    echo All services started!
    echo Frontend: http://localhost:3000
    echo Backend: http://localhost:8080
    echo LLM Service: http://localhost:5000
    goto:eof
)

echo Usage: %0 {frontend^|backend^|llm^|all}
echo   frontend - Start only the frontend
echo   backend  - Start only the backend
echo   llm      - Start only the LLM service
echo   all      - Start all services
goto:eof

:start_frontend
echo Starting Frontend ^(Vue3^)...
cd frontend
start npm run dev
cd ..
goto:eof

:start_backend
set PROFILE=%SPRING_PROFILE%
if "%PROFILE%"=="" set PROFILE=dev
echo Starting Backend ^(Spring Boot^) with profile: %PROFILE%...
cd backend
start mvn spring-boot:run -Dspring-boot.run.profiles=%PROFILE%
cd ..
goto:eof

:start_llm
echo Starting LLM Service ^(Python^)...
cd llm
if not exist venv (
    python -m venv venv
)
call venv\Scripts\activate.bat
pip install -r requirements.txt
start python api/app.py
cd ..
goto:eof
