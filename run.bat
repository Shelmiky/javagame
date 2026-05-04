@echo off
setlocal
if exist "%SystemRoot%\System32\chcp.com" "%SystemRoot%\System32\chcp.com" 65001 > nul
pushd "%~dp0"
set "JDK="

for /d %%D in ("tools\jdk-*") do (
    if exist "%%D\bin\java.exe" if exist "%%D\bin\javac.exe" set "JDK=%%D"
)

if "%JDK%"=="" (
    echo JDK not found in tools.
    pause
    exit /b 1
)

if exist "out" rmdir /s /q "out"
mkdir "out"
"%JDK%\bin\javac.exe" -encoding UTF-8 -d "out" src\penalty\GameConfig.java src\penalty\ShotBall.java src\penalty\Goalkeeper.java src\penalty\GameEngine.java src\penalty\GameFrame.java src\penalty\GamePanel.java src\penalty\Main.java
if errorlevel 1 (
    pause
    exit /b 1
)

"%JDK%\bin\java.exe" -cp "out" penalty.Main
popd
endlocal
