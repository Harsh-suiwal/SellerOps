@echo off
rem Starts SellerOps: database, build and Tomcat. Like "npm start". Stop it with Ctrl+C.
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install JDK 21, open a new window and try again.
  exit /b 1
)
if defined DB_URL goto build
docker compose up -d --wait
if errorlevel 1 (
  echo.
  echo MySQL did not start. Open Docker Desktop, wait until it is running, and try again.
  echo To use your own MySQL without Docker, see README.md.
  exit /b 1
)
:build
echo Building. The first run downloads libraries and takes a few minutes.
call mvnw.cmd -q package
if errorlevel 1 exit /b 1
echo Open http://localhost:8081 when you see "started on port".
call mvnw.cmd cargo:run
