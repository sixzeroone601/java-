@echo off
REM InventorySystem 启动脚本
REM 使用方法：双击 run.bat 或在命令行运行

set MVN_HOME=C:\Users\27983\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16
set MVN=%MVN_HOME%\bin\mvn.cmd

cd /d "%~dp0"

echo ==========================================
echo   InventorySystem 进销存管理系统
echo ==========================================
echo.
echo 正在启动应用，请稍候...
echo.

call "%MVN%" spring-boot:run

pause
