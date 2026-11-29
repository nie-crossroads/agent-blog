param(
    [Parameter(Mandatory = $true)][int]$Platform,
    [int]$Days = 3650
)
$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "E:\environment\Java\JDK\jdk21"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
$root = $PSScriptRoot
Set-Location $root

function Read-CadenzaRootKey([string]$Path) {
    if (-not (Test-Path $Path)) {
        return $null
    }
    foreach ($line in Get-Content -Path $Path -Encoding UTF8) {
        if ($line -match '^\s*root-key:\s*"?([^"#\s]+)"?\s*(#.*)?$') {
            return $Matches[1]
        }
    }
    return $null
}

$key = Read-CadenzaRootKey (Join-Path $root "application-local.yml")
if (-not $key) {
    $key = Read-CadenzaRootKey (Join-Path $root "src\main\resources\application-local.yml")
}
if (-not $key) {
    throw "未找到 blog.cadenza.root-key。请写在 application-local.yml。"
}

$out = Join-Path $root "target\cadenza-token"
New-Item -ItemType Directory -Force -Path $out | Out-Null
$sources = @(
    (Join-Path $root "src\main\java\com\blog\cadenza\CadenzaTokens.java"),
    (Join-Path $root "src\main\java\com\blog\cadenza\CadenzaTokenIssuer.java")
)
& javac -encoding UTF-8 -d $out @sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$env:BLOG_CADENZA_ROOT_KEY = $key
try {
    & java -cp $out com.blog.cadenza.CadenzaTokenIssuer $Platform $Days
    exit $LASTEXITCODE
} finally {
    Remove-Item Env:BLOG_CADENZA_ROOT_KEY -ErrorAction SilentlyContinue
}
