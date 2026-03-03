@echo off
chcp 65001 >nul
title ЕДА ИЗ ПЕЧИ v1.0.0
color 0A

cls
echo.
echo    ╔══════════════════════════════════════════════════════╗
echo    ║                                                      ║
echo    ║            ЕДА ИЗ ПЕЧИ - ЗАПУСК                     ║
echo    ║                                                      ║
echo    ║     Система управления доставкой готовой еды         ║
echo    ║                    Версия 1.0.0                      ║
echo    ║                                                      ║
echo    ╚══════════════════════════════════════════════════════╝
echo.
echo.

REM Проверка Java
echo    [1/3] Проверка Java...
java -version >nul 2>&1
if errorlevel 1 (
    echo           ✗ Java не установлена!
    echo.
    echo    Скачайте Java: https://www.java.com/ru/download/
    echo.
    pause
    exit /b 1
)
echo           ✓ Java найдена
timeout /t 1 >nul

REM Создание папок
if not exist "data" mkdir data
if not exist "data\backups" mkdir data\backups
if not exist "logs" mkdir logs
if not exist "receipts" mkdir receipts

REM Компиляция
echo    [2/3] Компиляция приложения...
if not exist "build" mkdir build
if not exist "build\classes" mkdir build\classes

javac -encoding UTF-8 -d build\classes -sourcepath src src\Main.java 2>build\errors.txt
if errorlevel 1 (
    echo           ✗ Ошибка компиляции!
    echo.
    echo    Проверьте файл build\errors.txt
    echo.
    type build\errors.txt
    pause
    exit /b 1
)
echo           ✓ Компиляция завершена
timeout /t 1 >nul

REM Запуск
echo    [3/3] Запуск приложения...
echo.
echo    ════════════════════════════════════════════════════════
echo.
cd build\classes
java Main
cd ..\..

if errorlevel 1 (
    echo.
    echo    ════════════════════════════════════════════════════════
    echo    Ошибка запуска! Проверьте logs\app.log
    echo    ════════════════════════════════════════════════════════
    pause
)
