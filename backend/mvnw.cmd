@REM Maven Wrapper Script for Windows
@REM Licensed to the Apache Software Foundation (ASF)

@IF "%__MVNW_ARG0_NAME__%"=="" (SET "MVN_CMD=%MAVEN_HOME%\bin\mvn.cmd")
@SET WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@"%JAVA_HOME%\bin\java.exe" ^
  -jar %WRAPPER_JAR% ^
  %*
