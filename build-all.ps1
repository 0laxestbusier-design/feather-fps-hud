# Builds BetterF3 jars for Fabric 1.21 through 1.21.11.
# Three API-compatible artifacts are produced (one jar cannot cover all 1.21.x).

$ErrorActionPreference = "Stop"
$ProjectRoot = $PSScriptRoot
$BackupRoot = Join-Path $ProjectRoot ".build-backup"
$DistRoot = Join-Path $ProjectRoot "dist"
$ClientSrc = Join-Path $ProjectRoot "src\client"
$MainResources = Join-Path $ProjectRoot "src\main\resources\fabric.mod.json"
$GradleProps = Join-Path $ProjectRoot "gradle.properties"

$Builds = @(
	@{
		Label = "1.21-1.21.8"
		JarSuffix = "1.21-1.21.8"
		Minecraft = "1.21.8"
		FabricApi = "0.136.1+1.21.8"
		McRange = ">=1.21- <=1.21.8"
		Variant = "1.21.8"
	}
	@{
		Label = "1.21.9-1.21.10"
		JarSuffix = "1.21.9-1.21.10"
		Minecraft = "1.21.10"
		FabricApi = "0.138.4+1.21.10"
		McRange = ">=1.21.9- <=1.21.10"
		Variant = "1.21.9"
	}
	@{
		Label = "1.21.11"
		JarSuffix = "1.21.11"
		Minecraft = "1.21.11"
		FabricApi = "0.141.4+1.21.11"
		McRange = ">=1.21.11- <1.22-"
		Variant = $null
	}
)

function Backup-Sources {
	if (-not (Test-Path $BackupRoot)) {
		Write-Host "Creating source backup..."
		New-Item -ItemType Directory -Path $BackupRoot -Force | Out-Null
		Copy-Item -Path $ClientSrc -Destination (Join-Path $BackupRoot "client") -Recurse -Force
		Copy-Item -Path $GradleProps -Destination (Join-Path $BackupRoot "gradle.properties") -Force
		Copy-Item -Path $MainResources -Destination (Join-Path $BackupRoot "fabric.mod.json") -Force
	}
}

function Restore-Sources {
	Write-Host "Restoring canonical 1.21.11 sources..."
	Remove-Item -Path $ClientSrc -Recurse -Force
	Copy-Item -Path (Join-Path $BackupRoot "client") -Destination $ClientSrc -Recurse -Force
	Copy-Item -Path (Join-Path $BackupRoot "gradle.properties") -Destination $GradleProps -Force
	Copy-Item -Path (Join-Path $BackupRoot "fabric.mod.json") -Destination $MainResources -Force
}

function Apply-Variant {
	param([string]$VariantName)

	if (-not $VariantName) {
		return
	}

	$VariantRoot = Join-Path $ProjectRoot "variants\$VariantName"
	if (-not (Test-Path $VariantRoot)) {
		throw "Missing variant folder: $VariantRoot"
	}

	Write-Host "Applying variant overlay: $VariantName"
	Copy-Item -Path (Join-Path $VariantRoot "client\*") -Destination $ClientSrc -Recurse -Force

	if ($VariantName -eq "1.21.8" -or $VariantName -eq "1.21.9") {
		$debugAccessor = Join-Path $ClientSrc "java\com\intersepter\featherfps\mixin\MinecraftDebugAccessor.java"
		if (Test-Path $debugAccessor) {
			Remove-Item -Path $debugAccessor -Force
		}
	}
}

function Set-GradleProperties {
	param(
		[string]$Minecraft,
		[string]$FabricApi
	)

	$content = Get-Content $GradleProps -Raw
	$content = $content -replace '(?m)^minecraft_version=.*$', "minecraft_version=$Minecraft"
	$content = $content -replace '(?m)^fabric_api_version=.*$', "fabric_api_version=$FabricApi"
	Set-Content -Path $GradleProps -Value $content -NoNewline
}

function Set-FabricModRange {
	param([string]$McRange)

	$json = Get-Content $MainResources -Raw
	$json = $json -replace '"minecraft":\s*"[^"]*"', "`"minecraft`": `"$McRange`""
	Set-Content -Path $MainResources -Value $json -NoNewline
}

Backup-Sources
New-Item -ItemType Directory -Path $DistRoot -Force | Out-Null

foreach ($build in $Builds) {
	Write-Host ""
	Write-Host "=== Building $($build.Label) ===" -ForegroundColor Cyan

	Restore-Sources
	Apply-Variant -VariantName $build.Variant
	Set-GradleProperties -Minecraft $build.Minecraft -FabricApi $build.FabricApi
	Set-FabricModRange -McRange $build.McRange

	Push-Location $ProjectRoot
	try {
		& .\gradlew.bat clean build --no-daemon
		if ($LASTEXITCODE -ne 0) {
			throw "Gradle build failed for $($build.Label)"
		}
	}
	finally {
		Pop-Location
	}

	$modVersion = (Select-String -Path $GradleProps -Pattern '^mod_version=(.+)$').Matches.Groups[1].Value
	$builtJar = Join-Path $ProjectRoot "build\libs\BetterF3-$modVersion.jar"
	$outJar = Join-Path $DistRoot "BetterF3-$modVersion-Fabric-$($build.JarSuffix).jar"
	Copy-Item -Path $builtJar -Destination $outJar -Force
	Write-Host "Output: $outJar" -ForegroundColor Green
}

Restore-Sources
Write-Host ""
Write-Host "All builds finished. Jars are in: $DistRoot" -ForegroundColor Green
