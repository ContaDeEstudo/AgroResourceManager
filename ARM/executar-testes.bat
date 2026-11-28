@echo off
setlocal
cd /d "%~dp0"
echo ==============================================
echo ARM - Execucao dos testes automatizados
echo ==============================================
where java >nul 2>&1
if errorlevel 1 (
  echo ERRO: Java nao foi encontrado no PATH.
  echo Instale o JDK 21 e tente novamente.
  pause
  exit /b 1
)
where mvn >nul 2>&1
if errorlevel 1 (
  echo ERRO: Maven nao foi encontrado no PATH.
  echo Abra o projeto no NetBeans e execute a meta Maven "clean test",
  echo ou configure o Maven 3.9 ou superior no PATH.
  pause
  exit /b 1
)
echo Executando mvn clean test...
mvn clean test
set RESULT=%ERRORLEVEL%
if not "%RESULT%"=="0" (
  echo.
  echo FALHA: verifique as mensagens acima e corrija os testes.
) else (
  echo.
  echo SUCESSO: a suite de testes terminou sem falhas.
  echo Consulte target\surefire-reports para os relatorios.
)
pause
exit /b %RESULT%
