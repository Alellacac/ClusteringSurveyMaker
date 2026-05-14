@echo off
setlocal

rem ============================================================================
rem Launch helper for Windows
rem - Uses Gradle to run the app in GUI (default) or terminal mode.
rem - Avoids bash/wsl dependencies.
rem
rem Usage:
rem   run-win.bat            (GUI)
rem   run-win.bat gui        (GUI)
rem   run-win.bat terminal   (consola)
rem   run-win.bat console    (alias de terminal)
rem ============================================================================

set "MODE=gui"

if /I "%~1"=="gui"      (set "MODE=gui" & shift)
if /I "%~1"=="terminal" (set "MODE=terminal" & shift)
if /I "%~1"=="console"  (set "MODE=terminal" & shift)

set "EXTRA_ARGS=%*"

echo Starting application in %MODE% mode via Gradle...
echo.

call gradlew.bat run --args="%MODE% %EXTRA_ARGS%"

endlocal
