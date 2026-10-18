<?php
/**
 * Cinifio High-Performance Video Stream Proxy
 * Solves Mixed Content (HTTP to HTTPS) & CORS for iOS Safari & Web
 * Supports HTTP Range Requests for instant scrubbing and smooth video playback
 * Designed & Developed with ❤️ by Nima Fadaei
 */

// Disable error reporting to prevent corrupting video stream
ini_set('display_errors', 0);
error_reporting(0);

// CORS headers
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, HEAD, OPTIONS");
header("Access-Control-Allow-Headers: Range, Content-Type, Accept, User-Agent, X-Requested-With");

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

// Security: Only allow valid HTTP / HTTPS video URLs
if (!preg_match('#^https?://#i', $rawUrl)) {
    http_response_code(400);
    header("Content-Type: text/plain; charset=utf-8");
    exit("Invalid URL schema");
}

// Prepare headers for upstream CDN
$headers = [
    'User-Agent: Cinifio-Android/2.0 (Linux; Android 14; Mobile)',
    'Referer: '
];

// Forward Range header if requested by browser (e.g. bytes=0-1048576)
if (isset($_SERVER['HTTP_RANGE'])) {
    $headers[] = 'Range: ' . $_SERVER['HTTP_RANGE'];
}

$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, $rawUrl);
curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true);
curl_setopt($ch, CURLOPT_MAXREDIRS, 5);
curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, false);
curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 8);
curl_setopt($ch, CURLOPT_TIMEOUT, 0); // No timeout for streaming
if (defined('CURL_IPRESOLVE_V4')) {
    curl_setopt($ch, CURLOPT_IPRESOLVE, CURL_IPRESOLVE_V4);
}

// Forward response headers from upstream video server to browser
curl_setopt($ch, CURLOPT_HEADERFUNCTION, function($curl, $header) {
    $len = strlen($header);
    $headerParts = explode(':', $header, 2);
    if (count($headerParts) === 2) {
        $name = strtolower(trim($headerParts[0]));
        $val = trim($headerParts[1]);
        if (in_array($name, ['content-type', 'content-length', 'content-range', 'accept-ranges', 'content-disposition'])) {
            header("$name: $val");
        }
    }
    return $len;
});

// Stream video chunks directly to browser
curl_setopt($ch, CURLOPT_WRITEFUNCTION, function($curl, $data) {
    echo $data;
    if (ob_get_level() > 0) {
        ob_flush();
    }
    flush();
    return strlen($data);
});

// Clear any output buffer before streaming binary data
if (ob_get_level() > 0) {
    ob_end_clean();
}

curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
if ($httpCode >= 200 && $httpCode < 400) {
    http_response_code($httpCode);
}
curl_close($ch);
exit();
