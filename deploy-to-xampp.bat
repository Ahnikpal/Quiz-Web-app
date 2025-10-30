@echo off
echo Deploying Quiz Management System to XAMPP...

REM Create directory if it doesn't exist
if not exist "C:\xampp\htdocs\quiz-system" mkdir "C:\xampp\htdocs\quiz-system"

REM Copy files
echo Copying web files...
xcopy "public\*" "C:\xampp\htdocs\quiz-system\" /E /Y

echo.
echo ✅ Deployment complete!
echo.
echo Access your website at:
echo http://localhost/quiz-system/
echo.
echo Make sure XAMPP Apache is running!
pause
