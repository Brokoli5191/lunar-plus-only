param(
  [string]$FixtureRoot = "$PSScriptRoot/../../build",
  [string]$Jdk = $env:JAVA_HOME,
  [string]$Lunar = "$HOME/.lunarclient/offline/multiver/lunar.jar",
  [string]$Mappings = "$HOME/.lunarclient/offline/multiver"
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path "$PSScriptRoot/..").Path
$loader = "$FixtureRoot/fabric-loader-0.20.1.jar"
$fixture = "$root/target/loader"
$probe = "$root/target/probe"
$serviceDir = "$fixture/META-INF/services"
New-Item -ItemType Directory -Force -Path $serviceDir | Out-Null
Set-Content -LiteralPath "$serviceDir/net.fabricmc.loader.impl.game.GameProvider" -Value 'check.CheckFabric' -Encoding ascii
& "$Jdk/bin/javac.exe" -proc:none -cp "$loader;$FixtureRoot/fabric-libs/*" -d $fixture "$PSScriptRoot/CheckFabric.java"
if ($LASTEXITCODE -ne 0) {throw 'Test adapter compilation failed'}
$version = ([xml](Get-Content "$root/pom.xml" -Raw)).project.version
$artifact = (Get-Item "$root/target/lunar-plus-only-fabric-26.3-26.4-$version.jar").FullName
& "$Jdk/bin/javac.exe" -proc:none -implicit:none -sourcepath "$fixture" -cp "$Lunar" -d $probe "$PSScriptRoot/WardrobeProbe.java"
if ($LASTEXITCODE -ne 0) {throw 'Probe compilation failed'}
foreach ($v in '26.3','26.4') {
  $game = "$root/target/check-$v"
  $mapping = "lunar-platform-mappings-v$($v.Replace('.','_')).jar"
  if (Test-Path "$Mappings/$mapping") { $mapping = "$Mappings/$mapping" } else { $mapping = "$FixtureRoot/$mapping" }
  $libs = (Get-ChildItem "$root/lib/$v" -Filter '*.jar' | Where-Object Name -ne 'classpath.jar').FullName -join ';'
  $files = "$Lunar;$mapping;$libs;$probe"
  New-Item -Path "$game/mods" -ItemType Directory -Force | Out-Null
  & "$Jdk/bin/javac.exe" -proc:none -cp "$Lunar;$root/lib/$v/classpath.jar;$artifact" -d $probe "$PSScriptRoot/CardCheck.java"
  if ($LASTEXITCODE -ne 0) {throw 'Module probe compilation failed'}
  & "$Jdk/bin/java.exe" "-Duser.home=$game" "-Dlunar.dataDir=$game/data" "-Djava.awt.headless=true" -cp "$files;$artifact" CardCheck *> "$game/cards.log"
  Get-Content "$game/cards.log" -Tail 4
  if ($LASTEXITCODE -ne 0 -or !(Select-String -Quiet -SimpleMatch 'PASS native Lunar profile' -Path "$game/cards.log")) {throw "Card test failed for $v"}
  Copy-Item -LiteralPath $artifact -Destination "$game/mods/fabric26.jar" -Force
  Push-Location $game
  try {
    & "$Jdk/bin/java.exe" "-Djava.awt.headless=true" "-Dmixin.debug.export=true" "-Dcheck.version=$v" "-Dcheck.libraries=$files" "-Duser.home=$game" "-Dlunar.dataDir=$game/data" -cp "$fixture;$loader;$FixtureRoot/fabric-libs/*" net.fabricmc.loader.impl.launch.knot.KnotClient *> smoke.log
    Get-Content smoke.log -Tail 18
    if ($LASTEXITCODE -ne 0 -or !(Select-String -Quiet -SimpleMatch "PASS Plus Only on Fabric $v" -Path smoke.log)) {throw "Test failed for $v"}
    # Keep the simulated client classes off the classpath of the other probes and out of the JAR.
    $operator = "$game/operator-test"
    $operatorClasspath = "$game/.mixin.out/class;$loader;$FixtureRoot/fabric-libs/*;$files;$artifact"
    $operatorSources = (Get-ChildItem "$PSScriptRoot/operator" -Filter '*.java').FullName
    & "$Jdk/bin/javac.exe" -proc:none -cp "$operatorClasspath" -d $operator $operatorSources
    if ($LASTEXITCODE -ne 0) {throw 'Operator probe compilation failed'}
    & "$Jdk/bin/java.exe" "-Duser.home=$game" "-Dlunar.dataDir=$game/data" "-Djava.awt.headless=true" -cp "$operator;$operatorClasspath" OperatorProbe *> operator.log
    Get-Content operator.log -Tail 4
    if ($LASTEXITCODE -ne 0 -or !(Select-String -Quiet -SimpleMatch "PASS Speclook" -Path operator.log)) {throw "Operator probe failed for $v"}
    & "$Jdk/bin/javac.exe" -proc:none -cp "$root/lib/$v/classpath.jar;$artifact" -d $probe "$PSScriptRoot/RecipeProbe.java" "$PSScriptRoot/GlintProbe.java"
    if ($LASTEXITCODE -ne 0) {throw 'Recipe probe compilation failed'}
    & "$Jdk/bin/java.exe" "-Duser.home=$game" "-Djava.awt.headless=true" -cp "$root/lib/$v/classpath.jar;$artifact;$probe" probe.RecipeProbe *> recipes.log
    Get-Content recipes.log -Tail 8
    if ($LASTEXITCODE -ne 0) {throw "Recipe test failed for $v"}
  } finally {Pop-Location}
}
