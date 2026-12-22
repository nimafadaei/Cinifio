import os
import base64
import subprocess

workspace = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
logo_path = os.path.join(workspace, "web", "public", "logo.png")

with open(logo_path, "rb") as f:
    logo_base64 = base64.b64encode(f.read()).decode("utf-8")

font_regular_path = os.path.join(workspace, "app", "src", "main", "res", "font", "vazirmatn_regular.ttf").replace("\\", "/")
font_bold_path = os.path.join(workspace, "app", "src", "main", "res", "font", "vazirmatn_bold.ttf").replace("\\", "/")
font_black_path = os.path.join(workspace, "app", "src", "main", "res", "font", "vazirmatn_black.ttf").replace("\\", "/")

html_content = f"""<!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
  <meta charset="UTF-8">
  <style>
    @font-face {{
      font-family: 'Vazirmatn';
      src: url('file:///{font_regular_path}') format('truetype');
      font-weight: 400;
    }}
    @font-face {{
      font-family: 'Vazirmatn';
      src: url('file:///{font_bold_path}') format('truetype');
      font-weight: 700;
    }}
    @font-face {{
      font-family: 'Vazirmatn';
      src: url('file:///{font_black_path}') format('truetype');
      font-weight: 900;
    }}

    * {{
      box-sizing: border-box;
      margin: 0;
      padding: 0;
    }}

    body {{
      width: 1080px;
      height: 1920px;
      background: radial-gradient(circle at 50% 20%, #151A2E 0%, #0B0D16 55%, #05060A 100%);
      font-family: 'Vazirmatn', sans-serif;
      color: #FFFFFF;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: space-between;
      padding: 70px 60px;
      overflow: hidden;
      position: relative;
    }}

    /* Background Ambient Lights */
    .ambient-glow-1 {{
      position: absolute;
      top: 15%;
      left: 10%;
      width: 450px;
      height: 450px;
      background: radial-gradient(circle, rgba(255, 184, 0, 0.18) 0%, transparent 70%);
      pointer-events: none;
      filter: blur(50px);
    }}
    .ambient-glow-2 {{
      position: absolute;
      bottom: 20%;
      right: 5%;
      width: 480px;
      height: 480px;
      background: radial-gradient(circle, rgba(0, 242, 254, 0.14) 0%, transparent 70%);
      pointer-events: none;
      filter: blur(50px);
    }}

    /* Header */
    .header {{
      display: flex;
      flex-direction: column;
      align-items: center;
      text-align: center;
      z-index: 10;
    }}
    .logo-badge {{
      width: 120px;
      height: 120px;
      border-radius: 34px;
      box-shadow: 0 12px 40px rgba(255, 184, 0, 0.45);
      border: 3px solid rgba(255, 184, 0, 0.7);
      margin-bottom: 24px;
    }}
    .tagline-pill {{
      display: inline-flex;
      align-items: center;
      gap: 10px;
      padding: 8px 22px;
      border-radius: 30px;
      background: rgba(255, 184, 0, 0.14);
      border: 1.5px solid rgba(255, 184, 0, 0.5);
      color: #FFB800;
      font-size: 22px;
      font-weight: 700;
      margin-bottom: 18px;
    }}
    .main-title {{
      font-size: 50px;
      font-weight: 900;
      line-height: 1.35;
      background: linear-gradient(135deg, #FFFFFF 40%, #FFB800 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      margin-bottom: 12px;
    }}
    .sub-title {{
      font-size: 25px;
      color: #9BA3AF;
      font-weight: 400;
      max-width: 820px;
      line-height: 1.6;
    }}

    /* Main Container: Mockup & Steps */
    .content-grid {{
      width: 100%;
      display: flex;
      gap: 40px;
      align-items: center;
      justify-content: center;
      z-index: 10;
      margin: 30px 0;
    }}

    /* iPhone Frame */
    .phone-mockup {{
      width: 440px;
      height: 900px;
      background: #111420;
      border-radius: 56px;
      border: 7px solid #2B334D;
      box-shadow: 0 25px 70px rgba(0, 0, 0, 0.85), 0 0 30px rgba(255, 184, 0, 0.2);
      position: relative;
      overflow: hidden;
      display: flex;
      flex-direction: column;
    }}
    /* Dynamic Island */
    .dynamic-island {{
      width: 120px;
      height: 32px;
      background: #000;
      border-radius: 20px;
      align-self: center;
      margin-top: 14px;
      z-index: 20;
    }}
    /* Safari Address Bar */
    .safari-top-bar {{
      margin: 16px 20px 0 20px;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 16px;
      padding: 10px 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      font-size: 16px;
      color: #DDD;
      font-weight: 500;
      direction: ltr;
    }}
    .lock-icon {{
      width: 14px;
      height: 14px;
      fill: #FFB800;
    }}
    /* Phone Screen Content */
    .phone-screen {{
      flex: 1;
      padding: 24px 20px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      text-align: center;
      background: linear-gradient(180deg, #111420 0%, #0A0C14 100%);
    }}
    .phone-app-logo {{
      width: 90px;
      height: 90px;
      border-radius: 26px;
      border: 2px solid #FFB800;
      box-shadow: 0 8px 30px rgba(255, 184, 0, 0.4);
      margin-bottom: 16px;
    }}
    .phone-app-title {{
      font-size: 26px;
      font-weight: 900;
      color: #FFB800;
      letter-spacing: 1px;
    }}
    .phone-app-desc {{
      font-size: 15px;
      color: #9BA3AF;
      margin-top: 8px;
    }}

    /* Safari Bottom Bar */
    .safari-bottom-bar {{
      height: 70px;
      background: rgba(20, 24, 38, 0.95);
      border-top: 1px solid rgba(255, 255, 255, 0.1);
      display: flex;
      align-items: center;
      justify-content: space-around;
      padding: 0 16px;
    }}
    .safari-icon {{
      width: 28px;
      height: 28px;
      fill: #4FACFE;
    }}
    .safari-share-highlight {{
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      width: 50px;
      height: 50px;
      border-radius: 50%;
      background: rgba(255, 184, 0, 0.25);
      border: 2px solid #FFB800;
      box-shadow: 0 0 20px #FFB800;
      animation: pulse 2s infinite;
    }}
    .safari-share-highlight svg {{
      width: 26px;
      height: 26px;
      stroke: #FFB800;
    }}

    /* Step Cards List */
    .steps-list {{
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 24px;
    }}

    .step-card {{
      background: rgba(24, 30, 48, 0.85);
      border: 2px solid rgba(255, 255, 255, 0.1);
      border-radius: 28px;
      padding: 26px 28px;
      display: flex;
      align-items: flex-start;
      gap: 22px;
      box-shadow: 0 12px 35px rgba(0, 0, 0, 0.4);
      position: relative;
    }}
    .step-card.active {{
      border-color: #FFB800;
      background: linear-gradient(135deg, rgba(32, 40, 65, 0.95) 0%, rgba(20, 25, 42, 0.95) 100%);
      box-shadow: 0 14px 40px rgba(0, 0, 0, 0.6), 0 0 25px rgba(255, 184, 0, 0.25);
    }}

    .step-number {{
      width: 58px;
      height: 58px;
      border-radius: 50%;
      background: linear-gradient(135deg, #FFB800 0%, #FF8800 100%);
      color: #11131A;
      font-size: 28px;
      font-weight: 900;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      box-shadow: 0 6px 18px rgba(255, 184, 0, 0.45);
    }}

    .step-body {{
      display: flex;
      flex-direction: column;
      gap: 6px;
    }}
    .step-title {{
      font-size: 25px;
      font-weight: 900;
      color: #FFFFFF;
    }}
    .step-desc {{
      font-size: 19px;
      color: #A0AAB8;
      line-height: 1.55;
    }}
    .step-desc strong {{
      color: #FFB800;
    }}

    .step-pill {{
      display: inline-flex;
      align-items: center;
      gap: 8px;
      background: rgba(255, 255, 255, 0.1);
      padding: 4px 12px;
      border-radius: 8px;
      font-size: 17px;
      color: #FFF;
      font-weight: 700;
      width: fit-content;
      margin-top: 4px;
      border: 1px solid rgba(255, 255, 255, 0.2);
    }}

    /* Footer */
    .footer {{
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: space-between;
      border-top: 2px solid rgba(255, 255, 255, 0.1);
      padding-top: 28px;
      z-index: 10;
    }}
    .footer-left {{
      display: flex;
      flex-direction: column;
      gap: 4px;
    }}
    .footer-url {{
      font-size: 26px;
      font-weight: 900;
      color: #FFB800;
      direction: ltr;
      letter-spacing: 0.5px;
    }}
    .footer-note {{
      font-size: 18px;
      color: #7E8796;
    }}
    .footer-badge {{
      display: flex;
      align-items: center;
      gap: 12px;
      background: rgba(255, 184, 0, 0.12);
      border: 1.5px solid rgba(255, 184, 0, 0.45);
      border-radius: 20px;
      padding: 10px 24px;
      color: #FFB800;
      font-size: 20px;
      font-weight: 800;
    }}
  </style>
</head>
<body>
  <div class="ambient-glow-1"></div>
  <div class="ambient-glow-2"></div>

  <!-- Header -->
  <div class="header">
    <img src="data:image/png;base64,{logo_base64}" class="logo-badge" alt="Cinifio">
    <div class="tagline-pill">ویژه کاربران آیفون و آیپد (iOS)</div>
    <h1 class="main-title">راهنمای نصب اپلیکیشن Cinifio در ۳ مرحله</h1>
    <p class="sub-title">بدون نیاز به اپ‌استور، بدون هزینه اشتراک و بدون هیچ‌گونه ریسک ابطال سرتیفیکیت</p>
  </div>

  <!-- Content Grid: Phone Mockup + Steps -->
  <div class="content-grid">
    <!-- Phone Mockup -->
    <div class="phone-mockup">
      <div class="dynamic-island"></div>
      
      <div class="safari-top-bar">
        <svg class="lock-icon" viewBox="0 0 24 24"><path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z"/></svg>
        <span>cinifio.nimaafadaei.ir</span>
      </div>

      <div class="phone-screen">
        <img src="data:image/png;base64,{logo_base64}" class="phone-app-logo" alt="Cinifio">
        <div class="phone-app-title">CINIFIO</div>
        <div class="phone-app-desc">سینما و سریال بدون مرز با کیفیت 4K</div>
        <div style="margin-top: 20px; padding: 8px 18px; border-radius: 20px; background: rgba(255,184,0,0.15); border: 1px solid #FFB800; color: #FFB800; font-size: 14px; font-weight: 700;">آماده نصب در هوم‌اسکرین</div>
      </div>

      <!-- Safari Bottom Bar -->
      <div class="safari-bottom-bar">
        <svg class="safari-icon" viewBox="0 0 24 24"><path d="M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z"/></svg>
        <svg class="safari-icon" viewBox="0 0 24 24"><path d="M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"/></svg>
        <div class="safari-share-highlight">
          <svg viewBox="0 0 24 24" fill="none" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <path d="M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8"/>
            <polyline points="16 6 12 2 8 6"/>
            <line x1="12" y1="2" x2="12" y2="15"/>
          </svg>
        </div>
        <svg class="safari-icon" viewBox="0 0 24 24"><path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/></svg>
        <svg class="safari-icon" viewBox="0 0 24 24"><path d="M19 4H5c-1.11 0-2 .9-2 2v12c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.89-2-2-2zm0 14H5V8h14v10z"/></svg>
      </div>
    </div>

    <!-- Steps Column -->
    <div class="steps-list">
      <!-- Step 1 -->
      <div class="step-card active">
        <div class="step-number">۱</div>
        <div class="step-body">
          <div class="step-title">باز کردن لینک در سافاری</div>
          <div class="step-desc">آدرس <strong>cinifio.nimaafadaei.ir</strong> را در مرورگر <strong>Safari</strong> باز کرده و در نوار پایین روی دکمه <strong>Share (اشتراک‌گذاری 📤)</strong> ضربه بزنید.</div>
        </div>
      </div>

      <!-- Step 2 -->
      <div class="step-card active">
        <div class="step-number">۲</div>
        <div class="step-body">
          <div class="step-title">انتخاب افزودن به صفحه اصلی</div>
          <div class="step-desc">در منوی باز شده، کمی به پایین اسکرول کنید و روی گزینه زیر بزنید:</div>
          <div class="step-pill">
            <span>➕</span>
            <span>Add to Home Screen (افزودن به صفحه اصلی)</span>
          </div>
        </div>
      </div>

      <!-- Step 3 -->
      <div class="step-card active">
        <div class="step-number">۳</div>
        <div class="step-body">
          <div class="step-title">لمس دکمه Add و اتمام نصب</div>
          <div class="step-desc">در بالای صفحه روی دکمه <strong>Add (افزودن)</strong> بزنید. آیکون طلایی Cinifio به عنوان اپلیکیشن تمام‌صفحه به گوشی شما اضافه شد!</div>
        </div>
      </div>
    </div>
  </div>

  <!-- Footer -->
  <div class="footer">
    <div class="footer-left">
      <div class="footer-url">cinifio.nimaafadaei.ir</div>
      <div class="footer-note">Made With ❤️ by Nima Fadaei</div>
    </div>
    <div class="footer-badge">
      <span>🛡️</span>
      <span>نصب پایدار و دائمی iOS • بدون ابطال</span>
    </div>
  </div>
</body>
</html>
"""

html_path = os.path.join(workspace, "scripts", "guide_fa.html")
with open(html_path, "w", encoding="utf-8") as f:
    f.write(html_content)

print("HTML written successfully:", html_path)
