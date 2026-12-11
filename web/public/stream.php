<?php
/**
 * Cinifio High-Performance Video Stream Proxy
 * ---------------------------------------------------------------
 * 1. Proxies MP4 / MKV progressive streams with full HTTP Range
 *    support (instant scrubbing / seeking) and correct content type.
 * 2. Passes through HLS (m3u8) playlists, rewriting segment URLs so
 *    they also route through this proxy (avoids mixed-content & CORS).
 *
 * Solves browser Mixed-Content blocking (HTTP -> HTTPS) for iOS Safari
 * and desktop browsers. The heavy MKV -> HLS remux is handled by hls.php.
 *
 * Designed & Developed with ❤️ by Nima Fadaei
 */

ini_set('display_errors', 0);
error_reporting(0);

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, HEAD, OPTIONS");
header("Access-Control-Allow-Headers: Range, Content-Type, Accept, User-Agent, X-Requested-With");
header("Access-Control-Expose-Headers: Content-Length, Content-Range, Accept-Ranges, Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$rawUrl = isset($_GET['url']) ? trim($_GET['url']) : '';
if (empty($rawUrl)) {
    http_response_code(400);
    header("Content-Type: text/plain; charset=utf-8");
    exit("Missing stream URL");
}

if (!preg_match('#^https?://#i', $rawUrl)) {
    http_response_code(400);
    header("Content-Type: text/plain; charset=utf-8");
    exit("Invalid URL schema");
}

// ---------------------------------------------------------------------------
// HLS PASSTHROUGH (m3u8 playlist + segment files)
// ---------------------------------------------------------------------------
$isHls = isset($_GET['hls']) || preg_match('#\.m3u8(\?|$)#i', $rawUrl);

if ($isHls) {
    $seg = isset($_GET['seg']) ? basename($_GET['seg']) : '';
    if ($seg !== '') {
        // Proxy a single HLS segment (video/mp2t)
        $segUrl = dirname($rawUrl) . '/' . $seg;
        cinifio_proxy($segUrl, "video/mp2t");
        exit();
    }

    // Proxy the playlist and rewrite relative segment references
    $ch = curl_init();
    curl_setopt($ch, CURLOPT_URL, $rawUrl);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true);
    curl_setopt($ch, CURLOPT_MAXREDIRS, 5);
    curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
    curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, false);
    curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 8);
    curl_setopt($ch, CURLOPT_TIMEOUT, 15);
    curl_setopt($ch, CURLOPT_USERAGENT, 'Cinifio-Android/2.0');
    $playlist = curl_exec($ch);
    $code = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);

    if ($playlist === false || $code >= 400) {
        http_response_code(502);
        exit("Failed to fetch HLS playlist");
    }

    $self = isset($_SERVER['PHP_SELF']) ? $_SERVER['PHP_SELF'] : 'stream.php';
    $base = $self . '?hls=1&url=' . urlencode($rawUrl) . '&seg=';

    // Rewrite relative/absolute segment lines
    $playlist = preg_replace_callback(
        '#(^|\n)([^\n#][^\n]*\.ts[^\n]*)#',
        function ($m) use ($base) {
            $segUrl = trim($m[2]);
            if (preg_match('#^https?://#i', $segUrl)) {
                return $m[1] . $base . rawurlencode($segUrl);
            }
            return $m[1] . $base . rawurlencode($segUrl);
        },
        $playlist
    );

    header("Content-Type: application/vnd.apple.mpegurl");
    header("Cache-Control: no-store");
    echo $playlist;
    exit();
}

// ---------------------------------------------------------------------------
// PROGRESSIVE MP4 / MKV PROXY (with Range support)
// ---------------------------------------------------------------------------
$ext = strtolower(pathinfo(parse_url($rawUrl, PHP_URL_PATH), PATHINFO_EXTENSION));
$defaultType = ($ext === 'mkv') ? 'video/x-matroska' : (($ext === 'webm') ? 'video/webm' : 'video/mp4');
cinifio_proxy($rawUrl, $defaultType);
exit();

// ---------------------------------------------------------------------------
// Shared streaming proxy with Range forwarding
// ---------------------------------------------------------------------------
function cinifio_proxy($url, $defaultType) {
    $headers = [
        'User-Agent: Cinifio-Android/2.0 (Linux; Android 14; Mobile)',
        'Referer: '
    ];

    if (isset($_SERVER['HTTP_RANGE'])) {
        $headers[] = 'Range: ' . $_SERVER['HTTP_RANGE'];
    }

    $ch = curl_init();
    curl_setopt($ch, CURLOPT_URL, $url);
    curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true);
    curl_setopt($ch, CURLOPT_MAXREDIRS, 5);
    curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
    curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
    curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, false);
    curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 8);
    curl_setopt($ch, CURLOPT_TIMEOUT, 0);
    if (defined('CURL_IPRESOLVE_V4')) {
        curl_setopt($ch, CURLOPT_IPRESOLVE, CURL_IPRESOLVE_V4);
    }

    $typeSet = false;
    curl_setopt($ch, CURLOPT_HEADERFUNCTION, function ($curl, $header) use (&$typeSet, $defaultType) {
        $len = strlen($header);
        $parts = explode(':', $header, 2);
        if (count($parts) === 2) {
            $name = strtolower(trim($parts[0]));
            $val = trim($parts[1]);
            if (in_array($name, ['content-type', 'content-length', 'content-range', 'accept-ranges', 'content-disposition'])) {
                header("$name: $val");
                if ($name === 'content-type') $typeSet = true;
            }
        }
        return $len;
    });

    curl_setopt($ch, CURLOPT_WRITEFUNCTION, function ($curl, $data) {
        echo $data;
        if (ob_get_level() > 0) {
            ob_flush();
        }
        flush();
        return strlen($data);
    });

    if (ob_get_level() > 0) {
        ob_end_clean();
    }

    // Set a sensible default content type before headers flush
    if (!$typeSet) {
        header("Content-Type: $defaultType");
    }
    header("Accept-Ranges: bytes");

    curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    if ($httpCode >= 200 && $httpCode < 400) {
        http_response_code($httpCode);
    }
    curl_close($ch);
}
