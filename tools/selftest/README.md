# Project files self-test

Plain-JDK checks for `ProjectSearchEngine` and `ProjectFileOps` (no Android needed):

    J=app/src/main/java/com/archerx/ide/core/files
    javac -d /tmp/out $J/ProjectSearchEngine.java $J/ProjectFileOps.java tools/selftest/ProjectFilesSelfTest.java
    java -cp /tmp/out ProjectFilesSelfTest
