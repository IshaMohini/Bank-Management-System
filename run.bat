@echo off
setlocal enabledelayedexpansion

echo === Compiling Bank Management System ===
if not exist bin mkdir bin

set "SOURCES="
for /R src %%f in (*.java) do (
    set "SOURCES=!SOURCES! "%%f""
)

javac -d bin %SOURCES%
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

echo Compilation succeeded!

set "CP=bin"
for %%j in (lib\*.jar) do (
    set "CP=!CP!;%%j"
)

echo Launching Bank Management System...
java -cp "%CP%" Main

