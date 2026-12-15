& "$env:JAVA_HOME\bin\javac" -d build/checks src/main/java/studio/slingwake/game/Race.java tools/Checks.java
if($LASTEXITCODE){exit 1}
& "$env:JAVA_HOME\bin\java" -cp build/checks studio.slingwake.game.Checks
exit $LASTEXITCODE
