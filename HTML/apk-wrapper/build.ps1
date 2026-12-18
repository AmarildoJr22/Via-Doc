# build.ps1 - APK (WebView + servidor local), sem Gradle.
# Roda desta pasta: powershell -ExecutionPolicy Bypass -File .\build.ps1
#   sem parametro: menu de testes -> .\build\via-doc-teste.apk
#   -App:          app final (index.html) -> .\build\via-doc-app.apk
#   -Release:      APK sem depuracao (WebView nao pode ser inspecionado por ADB)
param([switch]$App, [switch]$Release)
$ErrorActionPreference = "Stop"

$sdk  = "$env:LOCALAPPDATA\Android\Sdk"
$bt   = "$sdk\build-tools\36.0.0"
$jar  = "$sdk\platforms\android-37.0\android.jar"
$jdk  = "$env:JAVA_HOME\bin"
$root = $PSScriptRoot
$html = (Resolve-Path "$root\..").Path
$out  = "$root\build"
$libs = "$root\libs\zxing-core-3.5.3.jar"
$apk  = if ($App) { "via-doc-app.apk" } else { "via-doc-teste.apk" }

Remove-Item "$out" -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path "$out\gen","$out\classes","$out\dex" | Out-Null

# -Release: mesmo manifest com debuggable=false (sem isso o WebView fica inspecionavel por ADB)
$manifest = "$root\AndroidManifest.xml"
if ($Release) {
  $manifest = "$out\AndroidManifest.xml"
  $txt = [System.IO.File]::ReadAllText("$root\AndroidManifest.xml").Replace('android:debuggable="true"','android:debuggable="false"')
  [System.IO.File]::WriteAllText($manifest, $txt, [System.Text.UTF8Encoding]::new($false))
}

# assets: sempre remontados a partir do HTML do projeto (nada de copia manual)
$assets = "$root\assets"
Remove-Item $assets -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $assets | Out-Null
if ($App) {
  # app oficial: usa indexoficial.html quando existir; index.html fica como backup
  $entradaApp = if (Test-Path "$html\indexoficial.html") { "$html\indexoficial.html" } else { "$html\index.html" }
  Copy-Item $entradaApp "$assets\index.html"
} else {
  Copy-Item "$root\menu.html" "$assets\index.html"
  Copy-Item "$html\teste-A-zxing-offline.html" "$assets\teste-a.html"
  Copy-Item "$html\teste-B-jsqr-boletodesc-offline.html" "$assets\teste-b.html"
  Copy-Item "$html\teste-C-zxing-boletodesc-offline.html" "$assets\teste-c.html"
Copy-Item "$html\teste-D-alteracoes-1-5.html" "$assets\teste-d.html"
Copy-Item "$html\teste-E-controle-validade.html" "$assets\teste-e.html"
Copy-Item "$root\mockups-abertura.html" "$assets\mockups.html"
}
Copy-Item "$html\manifest.webmanifest","$html\sw.js","$html\icon-192.png","$html\icon-512.png","$html\icon.svg" $assets
Copy-Item "$html\vendor" $assets -Recurse

function Step($nome, $bloco) {
  Write-Host "`n=== $nome ===" -ForegroundColor Cyan
  & $bloco
  if ($LASTEXITCODE -ne 0) { throw "FALHOU: $nome (exit $LASTEXITCODE)" }
}

Step "aapt2 compile" { & "$bt\aapt2.exe" compile --dir "$root\res" -o "$out\res.zip"; }
Step "aapt2 link"    { & "$bt\aapt2.exe" link -o "$out\base.apk" -I $jar --manifest $manifest --java "$out\gen" "$out\res.zip"; }

$javas = @(Get-ChildItem "$root\java","$out\gen" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
Write-Host "`n=== javac ($($javas.Count) arquivos) ===" -ForegroundColor Cyan
& "$jdk\javac.exe" -source 17 -target 17 -nowarn -classpath "$jar;$libs" -d "$out\classes" $javas
if ($LASTEXITCODE -ne 0) { throw "FALHOU: javac" }

Step "jar classes"   { & "$jdk\jar.exe" cf "$out\classes.jar" -C "$out\classes" .; }
Step "d8"            { & "$bt\d8.bat" --min-api 24 --lib $jar --output "$out\dex" "$out\classes.jar" $libs; }

Write-Host "`n=== adiciona assets + classes.dex ao APK ===" -ForegroundColor Cyan
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$out\base.apk", 'Update')
try {
  # assets: nome do entry sempre com '/' (aapt2 no Windows grava '\' em subpastas)
  foreach ($f in Get-ChildItem $assets -Recurse -File) {
    $rel = $f.FullName.Substring($assets.Length + 1).Replace('\','/')
    $entryName = "assets/$rel"
    $old = $zip.GetEntry($entryName)
    if ($old) { $old.Delete() }
    [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $f.FullName, $entryName, 'Optimal') | Out-Null
  }
  $entry = $zip.GetEntry("classes.dex")
  if ($entry) { $entry.Delete() }
  [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$out\dex\classes.dex", "classes.dex", 'Optimal') | Out-Null
} finally { $zip.Dispose() }

Step "zipalign"      { & "$bt\zipalign.exe" -f -p 4 "$out\base.apk" "$out\aligned.apk"; }
Step "apksigner"     { & "$bt\apksigner.bat" sign --ks "$env:USERPROFILE\.android\debug.keystore" --ks-pass pass:android --key-pass pass:android --ks-key-alias androiddebugkey --out "$out\$apk" "$out\aligned.apk"; }
Step "verifica"      { & "$bt\apksigner.bat" verify --print-certs "$out\$apk"; }

Write-Host "`n=== badging ===" -ForegroundColor Cyan
& "$bt\aapt2.exe" dump badging "$out\$apk" | Select-Object -First 12

Write-Host "`nAPK: $out\$apk" -ForegroundColor Green
"tamanho: " + [math]::Round((Get-Item "$out\$apk").Length/1MB, 2) + " MB"