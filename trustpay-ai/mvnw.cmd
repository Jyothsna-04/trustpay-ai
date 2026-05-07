@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script (Windows)
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET "MVN_CMD=mvnw.cmd")
@SET MAVEN_PROJECTBASEDIR=%~dp0
@SET MAVEN_OPTS=-Xms256m -Xmx512m

@SET WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
@SET DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

@IF NOT "%MVNW_VERBOSE%"=="" (
  @ECHO WRAPPER_JAR    = %WRAPPER_JAR%
  @ECHO WRAPPER_LAUNCHER = %WRAPPER_LAUNCHER%
)

@IF NOT EXIST %WRAPPER_JAR% (
  @ECHO Downloading Maven Wrapper jar from %DOWNLOAD_URL%...
  @powershell -Command "(New-Object Net.WebClient).DownloadFile('%DOWNLOAD_URL%', %WRAPPER_JAR%)"
)

@IF EXIST %WRAPPER_JAR% (
  @"%JAVA_HOME%\bin\java.exe" -cp %WRAPPER_JAR% %WRAPPER_LAUNCHER% %MAVEN_PROJECTBASEDIR% %*
) ELSE (
  @ECHO Error: Maven wrapper JAR could not be downloaded. Please install Maven manually.
  @EXIT /B 1
)
