# Clears Gradle init script cache to fix "Unsupported class file major version 69".
# Run this once, then sync the project again in Cursor/Android Studio.
$cachePath = "$env:USERPROFILE\.gradle\caches\8.6\scripts"
if (Test-Path $cachePath) {
    Remove-Item -Recurse -Force $cachePath
    Write-Host "Cleared: $cachePath"
} else {
    Write-Host "Path not found (already clear or different Gradle version): $cachePath"
}
