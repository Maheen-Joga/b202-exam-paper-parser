@echo off
rem Exam Paper Parser & Generator (requires Java 11+)
setlocal enabledelayedexpansion
set CP=build
for %%j in (lib\*.jar) do set CP=!CP!;%%j
java -cp "!CP!" com.papersetter.cli.Main %*
endlocal
