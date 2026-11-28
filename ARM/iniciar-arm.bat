@echo off
setlocal
cd /d "%~dp0"

echo ==============================================
echo ARM - Agro Resource Manager
echo ==============================================

REM Use JDK 21 when JAVA_HOME is not configured and the standard path exists.
if not defined JAVA_HOME if exist "%ProgramFiles%\Java\jdk-21\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Java\jdk-21"

set "MVN_CMD="
if exist "%ProgramFiles%\NetBeans-22\netbeans\java\maven\bin\mvn.cmd" set "MVN_CMD=%ProgramFiles%\NetBeans-22\netbeans\java\maven\bin\mvn.cmd"

REM If NetBeans 22 is not installed at the standard path, try Maven from PATH.
if not defined MVN_CMD (
    for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do (
        set "MVN_CMD=%%M"
        goto :maven_found
    )
)

:maven_found
if not defined MVN_CMD (
    echo ERRO: Maven nao foi encontrado.
    echo Abra a pasta ARM no NetBeans 22 como projeto Maven ou configure Maven no PATH.
    pause
    exit /b 1
)

where java >nul 2>&1
if errorlevel 1 (
    echo ERRO: Java nao foi encontrado. Configure o JDK 21 ou ajuste JAVA_HOME.
    pause
    exit /b 1
)

if not exist "arm-data" mkdir "arm-data"
echo.
echo Banco H2 local: os dados serao salvos na pasta arm-data.
echo Nao e necessario instalar PostgreSQL ou Docker.
echo Inicializando o ARM...
echo.
call "%MVN_CMD%" spring-boot:run
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" echo A aplicacao foi encerrada com erro. Confira as mensagens acima.
pause
exit /b %RESULT%
