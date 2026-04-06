@echo off
setlocal
 
:: Define default Chrome path (Windows)
set "EDGE_PATH=%ProgramFiles%\Microsoft\Edge\Application\msedge.exe"
 
:: Check if Chrome exists in default location, otherwise try ProgramFiles(x86)
if not exist "%EDGE_PATH%" (
    set "EDGE_PATH=%ProgramFiles(x86)%\Microsoft\Edge\Application\msedge.exe"
)
 
 
    :: Launch Chrome with remote debugging enabled
    start "" "%EDGE_PATH%" --remote-debugging-port=9224 --user-data-dir=""%CD%\edgeDebug""
) else (
    echo Chrome executable not found.
)
 
endlocal