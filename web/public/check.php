<?php
/**
 * Cinifio Server Diagnostic — checks ffmpeg / ffprobe availability
 * Upload this single file to your public_html and open it in a browser,
 * then DELETE it after checking.
 */

header("Content-Type: text/plain; charset=UTF-8");

function run_cmd($cmd) {
    if (!function_exists('exec')) {
        return "FAIL: exec() is disabled on this host";
    }
    $out = [];
    $code = -1;
    @exec($cmd . ' 2>&1', $out, $code);
    return implode("\n", $out);
}

echo "=== CINIFIO SERVER DIAGNOSTIC ===\n\n";

echo "[1] PHP version: " . PHP_VERSION . "\n\n";

echo "[2] exec() function: " . (function_exists('exec') ? "AVAILABLE" : "DISABLED") . "\n";
echo "[3] shell_exec() function: " . (function_exists('shell_exec') ? "AVAILABLE" : "DISABLED") . "\n";
echo "[4] proc_open() function: " . (function_exists('proc_open') ? "AVAILABLE" : "DISABLED") . "\n\n";

$ffmpeg = run_cmd('ffmpeg -version');
echo "[5] ffmpeg:\n";
echo ($ffmpeg !== '' && stripos($ffmpeg, 'ffmpeg version') !== false)
    ? substr($ffmpeg, 0, 200) . "\n=> ffmpeg IS INSTALLED ✅\n"
    : (($ffmpeg === '') ? "NOT FOUND ❌\n" : $ffmpeg . "\n");
echo "\n";

$ffprobe = run_cmd('ffprobe -version');
echo "[6] ffprobe:\n";
echo ($ffprobe !== '' && stripos($ffprobe, 'ffprobe version') !== false)
    ? substr($ffprobe, 0, 200) . "\n=> ffprobe IS INSTALLED ✅\n"
    : (($ffprobe === '') ? "NOT FOUND ❌\n" : $ffprobe . "\n");
echo "\n";

echo "=== DONE ===\n";
