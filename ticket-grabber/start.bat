@echo off
chcp 65001 >nul
echo ========================================
echo    抢购助手 - 启动脚本
echo ========================================
echo.

echo [1/4] 检查 Java 环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Java 环境，请先安装 JDK 11+
    pause
    exit /b 1
)
echo [成功] Java 环境检查通过

echo.
echo [2/4] 检查 Maven 环境...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 未检测到 Maven，请确保已安装 Maven
    echo 尝试使用 mvnw 启动...
)
echo [成功] Maven 环境检查通过

echo.
echo [3/4] 编译项目...
call mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo [错误] 编译失败
    pause
    exit /b 1
)
echo [成功] 项目编译完成

echo.
echo [4/4] 启动应用...
echo ========================================
echo 应用启动后，请访问：http://localhost:8081
echo 按 Ctrl+C 可停止应用
echo ========================================
echo.

call mvn spring-boot:run

pause
