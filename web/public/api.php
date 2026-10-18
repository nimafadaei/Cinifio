<?php
/**
 * Cinifio cPanel High-Resilience Cinema API Proxy
 * Connects to upstream cinema servers with multi-server fallback
 * Designed & Developed with ❤️ by Nima Fadaei
 */

// 1. CORS Headers
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With, Accept");
header("Content-Type: application/json; charset=UTF-8");

// Allow pre-flight OPTIONS request
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

// Disable PHP error output to prevent corrupting JSON
ini_set('display_errors', 0);
error_reporting(0);

// 2. Extract Requested Endpoint
$endpoint = '';

if (isset($_GET['endpoint']) && !empty($_GET['endpoint'])) {
    $endpoint = $_GET['endpoint'];
} elseif (isset($_SERVER['PATH_INFO']) && !empty($_SERVER['PATH_INFO'])) {
    $endpoint = $_SERVER['PATH_INFO'];
} elseif (isset($_SERVER['REQUEST_URI'])) {
    $uri = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
    if (preg_match('#/(?:api\.php/|api/)(.+)$#i', $uri, $matches)) {
        $endpoint = $matches[1];
    }
}

$endpoint = ltrim($endpoint, '/');

if (empty($endpoint)) {
    echo json_encode([
        "status" => "online",
        "app" => "Cinifio Cinema API",
        "author" => "Nima Fadaei",
        "time" => time()
    ]);
    exit();
}

// 3. Upstream Server Candidates (Ordered by latency & availability)
$candidates = [
    "https://server-hi-speed-iran.info/api/" . $endpoint,
    "https://hostinnegar.com/api/" . $endpoint,
    "https://windowsdiba.info/api/" . $endpoint
];

$success = false;
$output = null;

// 4. Try cURL first (fastest, supports SSL bypass & IPv4 resolution)
foreach ($candidates as $url) {
    if (!preg_match('/\.[a-z0-9]+$/i', $url) && substr($url, -1) !== '/') {
        $url .= '/';
    }

    if (function_exists('curl_init')) {
        $ch = curl_init();
        curl_setopt($ch, CURLOPT_URL, $url);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true);
        curl_setopt($ch, CURLOPT_MAXREDIRS, 5);
        curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
        curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, false);
        curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 6);
        curl_setopt($ch, CURLOPT_TIMEOUT, 15);
        // Automatically decompress gzip/deflate if upstream sends compressed data
        curl_setopt($ch, CURLOPT_ENCODING, "");
        if (defined('CURL_IPRESOLVE_V4')) {
            curl_setopt($ch, CURLOPT_IPRESOLVE, CURL_IPRESOLVE_V4);
        }
        curl_setopt($ch, CURLOPT_USERAGENT, 'Cinifio-Android/2.0 (Linux; Android 14; Mobile)');

        $result = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        curl_close($ch);

        if ($result !== false && $httpCode >= 200 && $httpCode < 400 && strlen($result) > 2) {
            $output = $result;
            $success = true;
            break;
        }
    }
}

// 5. Fallback to stream file_get_contents if cURL was blocked
if (!$success) {
    foreach ($candidates as $url) {
        if (!preg_match('/\.[a-z0-9]+$/i', $url) && substr($url, -1) !== '/') {
            $url .= '/';
        }
        $opts = [
            "http" => [
                "method" => "GET",
                "timeout" => 10,
                "header" => "User-Agent: Cinifio-Android/2.0\r\nAccept: application/json\r\n"
            ],
            "ssl" => [
                "verify_peer" => false,
                "verify_peer_name" => false
            ]
        ];
        $ctx = stream_context_create($opts);
        $res = @file_get_contents($url, false, $ctx);
        if ($res !== false && strlen($res) > 2) {
            $output = $res;
            $success = true;
            break;
        }
    }
}

// 6. Return response
if ($success && $output !== null) {
    // Add lightweight cache header for high speed (2 minutes)
    header("Cache-Control: public, max-age=120");
    echo $output;
} else {
    http_response_code(502);
    echo json_encode([
        "error" => "Upstream catalog unavailable",
        "endpoint" => $endpoint
    ]);
}
