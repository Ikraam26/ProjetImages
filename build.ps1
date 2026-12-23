# Compile le projet et cree cli.jar et gui.jar a la racine du projet.
# Necessite un JDK 17 ou plus recent : soit dans le PATH, soit indique par JAVA_HOME,
# soit passe en parametre :  .\build.ps1 -Jdk "C:\chemin\vers\jdk"
param([string]$Jdk = $env:JAVA_HOME)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

if ($Jdk) { $bin = Join-Path $Jdk 'bin' } else { $bin = Split-Path (Get-Command javac).Source }
$javac = Join-Path $bin 'javac.exe'
$jar   = Join-Path $bin 'jar.exe'

$classes = 'build\classes'
if (Test-Path build) { Remove-Item -Recurse -Force build }
New-Item -ItemType Directory -Force $classes | Out-Null

$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
& $javac -encoding UTF-8 --release 17 -cp 'lib\metadata-extractor-2.19.0.jar;lib\xmpcore-6.1.11.jar' -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw 'Echec de la compilation' }

# Les bibliotheques sont referencees par le manifeste : garder le dossier lib a cote des jars.
foreach ($nom in 'cli', 'gui') {
    $principale = if ($nom -eq 'cli') { 'cli.CLI' } else { 'gui.GUI' }
    $manifeste = "build\$nom.mf"
    @"
Main-Class: $principale
Class-Path: lib/metadata-extractor-2.19.0.jar lib/xmpcore-6.1.11.jar

"@ | Out-File -Encoding ascii $manifeste
    & $jar --create --file "$nom.jar" --manifest $manifeste -C $classes .
    if ($LASTEXITCODE -ne 0) { throw "Echec de creation de $nom.jar" }
    Write-Output "$nom.jar cree"
}
