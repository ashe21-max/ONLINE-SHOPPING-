@echo off
echo Compiling Online Shop Project...

REM Create output directories
if not exist "build\classes" mkdir "build\classes"

REM Classpath with all dependencies
set CLASSPATH=lib\javafx-base-20-win.jar;lib\javafx-controls-20-win.jar;lib\javafx-fxml-20-win.jar;lib\javafx-graphics-20-win.jar;lib\sqlite-jdbc-3.40.0.0.jar;lib\jbcrypt-0.4.jar;src\main\resources

REM Compile all Java files
echo Compiling Java source files...
javac -cp "%CLASSPATH%" -d build\classes -sourcepath src\main\java src\main\java\com\papantsh\onlineshop\*.java src\main\java\com\papantsh\onlineshop\dao\*.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo Copying resources...
    xcopy /E /I /Y "src\main\resources\*" "build\classes\"
    echo Build complete. Run with: java -cp "build\classes;lib\*" com.papantsh.onlineshop.Main
) else (
    echo Compilation failed!
)

pause
