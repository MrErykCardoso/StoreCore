@echo off
if not exist bin mkdir bin -ErrorAction SilentlyContinue
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse -Filter *.java src | % FullName)
java -cp "bin;lib/*" App
pause