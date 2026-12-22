# Cinifio for the web and iOS

A web app that can be added to the home screen of an iPhone or iPad. The front end is plain JavaScript built with Vite. Small PHP scripts fetch the catalogue and relay video.

## Develop

```bash
npm install
npm run dev -- --host
```

`--host` also shows an address that you can open from a phone on the same network. Vite does not run PHP, so check features that need the proxies on a PHP server.

## Deploy

1. Run `npm run build`.
2. Upload everything in `dist/` to the public folder of a host with PHP and cURL, such as a cPanel account. A static host like Netlify cannot run the PHP files.

| File | Purpose |
| --- | --- |
| `api.php` | Fetches the catalogue, with fallback servers |
| `stream.php` | Relays video over HTTPS with seeking support |
| `hls.php` | Converts MKV to HLS; needs `ffmpeg` on the server |
| `sw.js`, `manifest.json` | Offline cache and home screen installation |

> [!WARNING]
> `stream.php` and `hls.php` accept any address, so anyone who finds them can use your server and bandwidth as a proxy. Before a public deployment, limit them to the video hosts that you use.

## نصب روی آیفون

<div dir="rtl">

1. نشانی برنامه را در **Safari** باز کنید.
2. دکمه‌ی اشتراک‌گذاری (Share) را بزنید.
3. گزینه‌ی **Add to Home Screen** و سپس **Add** را انتخاب کنید.

</div>
