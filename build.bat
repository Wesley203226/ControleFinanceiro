@echo off
REM ============================================
REM Script para configurar JAVA_HOME e compilar
REM ============================================

echo.
echo ========================================
echo   Configurando Ambiente Gradle
echo ========================================
echo.

REM Definir JAVA_HOME
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"

REM Verificar se Java existe
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERRO: Java nao encontrado em %JAVA_HOME%
    echo.
    echo Procurando por Java...
    REM Tentar encontrar JDK
    if exist "C:\Program Files\Java" (
        echo Encontrado em C:\Program Files\Java
    )
    pause
    exit /b 1
)

echo [OK] JAVA_HOME configurado: %JAVA_HOME%
echo.

REM Verificar versao do Java
echo Verificando versao do Java...
call "%JAVA_HOME%\bin\java.exe" -version
echo.

REM Verificar Gradle
echo Verificando Gradle...
call .\gradlew --version
echo.

REM Executar clean build
echo.
echo ========================================
echo   Iniciando Build do Projeto
echo ========================================
echo.

call .\gradlew clean build

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   BUILD CONCLUIDO COM SUCESSO!
    echo ========================================
    echo.
    echo APK gerado em: app\build\outputs\apk\debug\app-debug.apk
    echo.
) else (
    echo.
    echo ========================================
    echo   ERRO NO BUILD!
    echo ========================================
    echo.
)

pause

