@echo off

for /f "tokens=2 delims==" %%a in ('wmic os get localdatetime /value') do set "dt=%%a"
set "YYYY=%dt:~0,4%"
set "MM=%dt:~4,2%"
set "DD=%dt:~6,2%"
set "HH=%dt:~8,2%"
set "Min=%dt:~10,2%"
set "Sec=%dt:~12,2%"
rem echo %YYYY%-%MM%-%DD%_%HH%:%Min%:%Sec%
set DATE_TIMER=%YYYY%%MM%%DD%%HH%%Min%%Sec%
set TIMER=%HH%%Min%%Sec%

set build_dir=%~dp0
echo build_dir=%build_dir%

rmdir /s /q build

call gradlew clean bootJar -x test
cd %build_dir%build\libs
@REM xcopy /y authn-api*.jar %build_dir%build\libs\authn-api.jar
ren %JAR_PREFIX%*.jar %JAR_NAME%
