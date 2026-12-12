@echo off
rem Kompilasi dan kemas SIJAHIT tanpa NetBeans (membutuhkan JDK 17)
if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes
mkdir dist\lib
dir /s /b src\*.java > build\sources.txt
javac -encoding UTF-8 --release 17 -d build\classes -cp lib\mariadb-java-client-2.7.6.jar @build\sources.txt
copy lib\*.jar dist\lib\ >nul
echo Main-Class: sijahit.Main> build\manifest.txt
echo Class-Path: lib/mariadb-java-client-2.7.6.jar>> build\manifest.txt
jar cfm dist\SIJAHIT.jar build\manifest.txt -C build\classes .
copy db.properties dist\ >nul
echo Selesai. Jalankan: cd dist ^&^& java -jar SIJAHIT.jar
