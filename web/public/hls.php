<?php
/**
 * Cinifio On-Demand HLS Transcoding Proxy
 * ---------------------------------------------------------------
 * Remuxes MKV / non-browser formats into HLS (m3u8 + .ts segments)
 * using ffmpeg `-c copy` (fast, no re-encode for H.264 sources).
 *
 * This is what makes the internal web player work on iOS Safari,
 * Chrome, Edge, Firefox and Android — the upstream catalog serves
 * movies as MKV, which browsers (especially iOS) cannot play natively.
 *
 * Requires: ffmpeg installed on the server (shared hosts: check cPanel
 * "Terminal" or ask support). If ffmpeg is missing, the player falls
 * back to native MKV playback (desktop) + VLC / Infuse (iOS).
 *
 * Designed & Developed with ❤️ by Nima Fadaei
 */

// 1. CORS + no-cache (HLS must not be cached by intermediaries)
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Range, Content-Type, Accept, User-Agent");
header("Cache-Control: no-store, no-cache, must-revalidate, max-age=0");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

ini_set('display_errors', 0);
error_reporting(0);

$rawUrl = isset($_GET['url']) ? trim($_GET['url']) : '';
if (empty($rawUrl)) {
    http_response_code(400);
    exit("Missing stream URL");
}

if (!preg_match('#^https?://#i', $rawUrl)) {
    http_response_code(400);
    exit("Invalid URL schema");
}

// ---------------------------------------------------------------------------
// ffmpeg availability check (cached in a static file to avoid re-exec cost)
// ---------------------------------------------------------------------------
function cinifio_ffmpeg_available() {
    $flag = sys_get_temp_dir() . '/cinifio_ffmpeg_ok';
    if (file_exists($flag) && (time() - filemtime($flag) < 300)) {
        return true;
    }
    $available = false;
    if (function_exists('exec')) {
        @exec('ffmpeg -version 2>&1', $out, $code);
        $available = ($code === 0);
    }
    if ($available) {
        @file_put_contents($flag, '1');
    }
    return $available;
}

// ---------------------------------------------------------------------------
// Cache directory per video URL
// ---------------------------------------------------------------------------
$cacheRoot = sys_get_temp_dir() . '/cinifio_hls';
if (!is_dir($cacheRoot)) {
    @mkdir($cacheRoot, 0777, true);
}
$cacheDir = $cacheRoot . '/' . md5($rawUrl);
if (!is_dir($cacheDir)) {
    @mkdir($cacheDir, 0777, true);
}
$playlistFile = $cacheDir . '/index.m3u8';
$lockFile = $cacheDir . '/transcoding.lock';

$action = isset($_GET['f']) ? $_GET['f'] : 'playlist';

// ---------------------------------------------------------------------------
// SEGMENT SERVING
// ---------------------------------------------------------------------------
if ($action === 'segment') {
    $seg = isset($_GET['n']) ? basename($_GET['n']) : '';
    $seg = preg_replace('/[^A-Za-z0-9_.\-]/', '', $seg);
    $segFile = $cacheDir . '/' . $seg;
    if ($seg !== '' && file_exists($segFile)) {
        header("Content-Type: video/mp2t");
        header("Content-Length: " . filesize($segFile));
        readfile($segFile);
        exit();
    }
    http_response_code(404);
    exit("Segment not found");
}

// ---------------------------------------------------------------------------
// PLAYLIST GENERATION & SERVING
// ---------------------------------------------------------------------------
if (!cinifio_ffmpeg_available()) {
    http_response_code(501);
    header("Content-Type: application/json");
    echo json_encode(["error" => "ffmpeg not available on server"]);
    exit();
}

// Launch transcoding in background if not already running / completed
$isTranscoding = file_exists($lockFile) && (time() - filemtime($lockFile) < 600);
$isDone = file_exists($playlistFile) && strpos(@file_get_contents($playlistFile), '#EXT-X-ENDLIST') !== false;

// Relative base used inside the playlist so every segment routes back through this proxy
$segBase = 'hls.php?url=' . urlencode($rawUrl) . '&f=segment&n=';

if (!$isDone && !$isTranscoding) {
    @file_put_contents($lockFile, (string) time());

    $segPattern = $cacheDir . '/seg_%05d.ts';
    // Copy video stream (fast), transcode audio to AAC for universal support.
    $cmd = 'ffmpeg -y -hide_banner -loglevel error'
         . ' -i ' . escapeshellarg($rawUrl)
         . ' -map 0:v:0 -map 0:a:0'
         . ' -c:v copy -c:a aac -b:a 128k'
         . ' -hls_time 6 -hls_list_size 0 -hls_playlist_type vod'
         . ' -hls_base_url ' . escapeshellarg($segBase)
         . ' -hls_segment_filename ' . escapeshellarg($segPattern)
         . ' ' . escapeshellarg($playlistFile)
         . ' > /dev/null 2>&1 &';

    @exec($cmd);
}

// Wait for the playlist to appear (first segments are produced quickly with copy)
$tries = 0;
while (!file_exists($playlistFile) && $tries < 30) {
    usleep(500000);
    $tries++;
}

if (!file_exists($playlistFile)) {
    http_response_code(503);
    header("Content-Type: application/json");
    echo json_encode(["error" => "transcoding timeout"]);
    exit();
}

$playlist = @file_get_contents($playlistFile);
if ($playlist === false) {
    http_response_code(500);
    exit("Failed to read playlist");
}

header("Content-Type: application/vnd.apple.mpegurl");
echo $playlist;
