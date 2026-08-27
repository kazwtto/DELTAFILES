@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License me.
@rem
@if "%DEBUG%"=="" @echo off
@if "%DEFAULT_JVM_OPTS%"=="" set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set GradleCmd=java -jar "%DIRNAME%gradle\wrapper\gradle-wrapper.jar" %*
%GradleCmd%
