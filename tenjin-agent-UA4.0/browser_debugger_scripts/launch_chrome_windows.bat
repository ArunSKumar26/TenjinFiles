@echo off
setlocal

:: Define default Chrome path (Windows)
set "CHROME_PATH=%ProgramFiles%\Google\Chrome\Application\chrome.exe"

:: Check if Chrome exists in default location, otherwise try ProgramFiles(x86)
if not exist "%CHROME_PATH%" (
    set "CHROME_PATH=%ProgramFiles(x86)%\Google\Chrome\Application\chrome.exe"
)

:: Check if Chrome exists
if exist "%CHROME_PATH%" (
    :: Define user data directory
    set "USER_DATA_DIR=chromeDebug"
    if not exist "%USER_DATA_DIR%" (
        mkdir "%USER_DATA_DIR%"
    )

    :: Launch Chrome with remote debugging enabled
    start "" "%CHROME_PATH%" --remote-debugging-port=9222 --user-data-dir="%USER_DATA_DIR%"
) else (
    echo Chrome executable not found.
)

endlocal
