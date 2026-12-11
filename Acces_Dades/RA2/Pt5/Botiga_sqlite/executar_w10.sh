export PATH="/c/Program Files/Apache NetBeans/jdk/bin:$PATH"
chcp.com 65001 > /dev/null
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp "out;lib/sqlite-jdbc.jar" BotigaOnline