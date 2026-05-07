@echo off
REM ================================================================
REM  TrustPay AI — Quick Start (Windows)
REM  Uses IntelliJ IDEA bundled Maven + JDK 17
REM ================================================================
SET JAVA_HOME=C:\Program Files\Java\jdk-17
SET MVN="C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven3\bin\mvn.cmd"

echo.
echo  ╔══════════════════════════════════════════╗
echo  ║        TrustPay AI — Starting...         ║
echo  ║    Smarter Banking Decisions              ║
echo  ╚══════════════════════════════════════════╝
echo.
echo  → Dashboard:   http://localhost:8080/dashboard
echo  → Analyze:     http://localhost:8080/transactions/analyze
echo  → Alerts:      http://localhost:8080/alerts
echo  → Audit Logs:  http://localhost:8080/audit
echo  → H2 Console:  http://localhost:8080/h2-console
echo.

%MVN% spring-boot:run
