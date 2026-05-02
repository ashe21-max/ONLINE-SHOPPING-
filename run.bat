@echo off
echo Running Online Shop Application...

REM Set JavaFX modules and suppress warnings
set JAVAFX_MODULES=--module-path lib --add-modules javafx.controls,javafx.fxml,javafx.graphics
set JVM_OPTIONS=--enable-native-access=javafx.graphics,org.xerial.sqlitejdbc -Dsun.misc.Unsafe.allocWarn=false

REM Run the application
java %JVM_OPTIONS% -cp "build\classes;lib\*" %JAVAFX_MODULES% com.papantsh.onlineshop.Main

if %ERRORLEVEL% NEQ 0 (
    echo Application failed to start!
    pause
)
