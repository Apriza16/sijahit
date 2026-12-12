#!/bin/sh
# Kompilasi dan kemas SIJAHIT tanpa NetBeans (membutuhkan JDK 17)
set -e
rm -rf build dist && mkdir -p build/classes dist/lib
javac -encoding UTF-8 --release 17 -d build/classes -cp lib/mariadb-java-client-2.7.6.jar $(find src -name '*.java')
cp lib/*.jar dist/lib/
printf 'Main-Class: sijahit.Main\nClass-Path: lib/mariadb-java-client-2.7.6.jar\n' > build/manifest.txt
jar cfm dist/SIJAHIT.jar build/manifest.txt -C build/classes .
cp db.properties dist/
echo "Selesai: jalankan dengan  cd dist && java -jar SIJAHIT.jar"
