package com.notess.myapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import android.provider.Settings;
import android.webkit.ValueCallback;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.view.WindowManager;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.net.URLDecoder;



public class MainActivity extends Activity {
    WebView w;
    ValueCallback<Uri[]> fc;
    ImageView sp;
    long t0;
    String lastUrl = "";
    long lastBack = 0;
    static final String POLY = "(function(){if(window.__anshN)return;window.__anshN=1;function N(t,o){o=o||{};try{AnshifyApp.notify(String(t),String(o.body||''))}catch(e){}}N.permission='granted';N.requestPermission=function(cb){if(cb)cb('granted');return Promise.resolve('granted')};window.Notification=N})();";
    static final String ERRJS = "(function(){if(window.__anshE)return;window.__anshE=1;function r(m){try{AnshifyApp.jsError(String(m).slice(0,600))}catch(e){}}window.addEventListener('error',function(e){r((e.message||'error')+' @ '+String(e.filename||'').split('/').pop()+':'+(e.lineno||0))});window.addEventListener('unhandledrejection',function(e){r('Promise: '+((e.reason&&e.reason.stack)||e.reason))});var ce=console.error;console.error=function(){try{r('console.error: '+[].slice.call(arguments).join(' '))}catch(x){}ce.apply(console,arguments)}})();";
    static final String HAPJS = "(function(){if(window.__anshH)return;window.__anshH=1;navigator.vibrate=function(p){try{AnshifyApp.vibratePattern(Array.isArray(p)?p.join(','):String(p))}catch(e){}return true};window.anshifyHaptic=function(t){try{AnshifyApp.haptic(String(t||'tap'))}catch(e){}};window.anshifyRumble=function(ms,s){try{AnshifyApp.rumble(ms||200,s==null?0.7:s)}catch(e){}};var g0=navigator.getGamepads&&navigator.getGamepads.bind(navigator);if(g0)navigator.getGamepads=function(){var a=g0();for(var i=0;i<a.length;i++){var p=a[i];if(p&&!p.vibrationActuator){try{p.vibrationActuator={playEffect:function(t,o){o=o||{};window.anshifyRumble(o.duration||200,o.strongMagnitude);return Promise.resolve('complete')},reset:function(){return Promise.resolve('complete')}}}catch(e){}}}return a}})();";
    static final String TTSJS = "(function(){if(window.__anshTTS)return;window.__anshTTS=1;var seq=0,map={},cur=null;\nfunction U(t){this.text=t===undefined?'':String(t);this.lang='';this.rate=1;this.pitch=1;this.volume=1;this.voice=null;this._l={};this.onstart=this.onend=this.onerror=this.onboundary=this.onpause=this.onresume=this.onmark=null}\nU.prototype.addEventListener=function(n,f){(this._l[n]=this._l[n]||[]).push(f)};\nU.prototype.removeEventListener=function(n,f){var a=this._l[n]||[];var i=a.indexOf(f);if(i>=0)a.splice(i,1)};\nfunction fire(u,type,extra){var e={type:type,target:u,utterance:u,charIndex:0,elapsedTime:0,name:'',error:extra||''};try{if(typeof u['on'+type]==='function')u['on'+type](e)}catch(x){}var a=(u._l[type]||[]).slice();for(var i=0;i<a.length;i++){try{a[i].call(u,e)}catch(x){}}}\nvar V=[{voiceURI:'device-en-US',name:'Device voice (English US)',lang:'en-US',localService:true,default:true},{voiceURI:'device-en-IN',name:'Device voice (English India)',lang:'en-IN',localService:true,default:false},{voiceURI:'device-hi-IN',name:'Device voice (Hindi)',lang:'hi-IN',localService:true,default:false}];\nvar S={speaking:false,pending:false,paused:false,onvoiceschanged:null,\ngetVoices:function(){return V.slice()},\nspeak:function(u){var id='u'+(++seq);map[id]=u;u.__id=id;S.speaking=true;var lang=u.lang||(u.voice&&u.voice.lang)||'';try{AnshifyApp.ttsSpeak(id,u.text,lang,Number(u.rate)||1,Number(u.pitch)||1)}catch(e){delete map[id];S.speaking=false;fire(u,'error','synthesis-failed')}},\ncancel:function(){var m=map;map={};S.speaking=false;S.pending=false;try{AnshifyApp.ttsStop()}catch(e){}for(var k in m)fire(m[k],'end')},\npause:function(){},resume:function(){},addEventListener:function(){},removeEventListener:function(){},dispatchEvent:function(){return true}};\nwindow.__anshTTSEvt=function(id,type,err){var u=map[id];if(!u)return;if(type==='end'||type==='error'){delete map[id];var any=false;for(var k in map){any=true;break}S.speaking=any}fire(u,type,err)};\ntry{Object.defineProperty(window,'speechSynthesis',{value:S,configurable:true,writable:true})}catch(e){window.speechSynthesis=S}\ntry{Object.defineProperty(window,'SpeechSynthesisUtterance',{value:U,configurable:true,writable:true})}catch(e){window.SpeechSynthesisUtterance=U}\ntry{if(S.onvoiceschanged)S.onvoiceschanged()}catch(e){}\n})();";
    android.speech.tts.TextToSpeech tts;
    boolean ttsReady = false;
    Uri camUri;
    PermissionRequest pendingPR;
    android.widget.TextView errBtn;
    java.util.ArrayList<String> jsErrs = new java.util.ArrayList<String>();
    static final String OFFLINE = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:0;background:#10151c;color:#e9eef5;font-family:sans-serif;display:flex;min-height:100vh;align-items:center;justify-content:center;text-align:center'><div style='padding:24px'><div style='font-size:56px'>&#128268;</div><h2>No connection</h2><p style='color:#8d9bb0'>This page could not load. Check your internet and try again.</p><button onclick='AnshifyApp.retry()' style='background:#35d07f;color:#06251a;border:0;border-radius:10px;padding:14px 28px;font-size:16px;font-weight:bold'>Retry</button></div></body></html>";
    

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        t0 = SystemClock.uptimeMillis();
        FrameLayout root = new FrameLayout(this);
        w = new WebView(this);
        root.addView(w, new FrameLayout.LayoutParams(-1, -1));
        sp = new ImageView(this);
        sp.setBackgroundColor(Color.parseColor("#ffffff"));
        sp.setImageResource(R.drawable.splash);
        sp.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(sp, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        
        w.addJavascriptInterface(new Bridge(), "AnshifyApp");
        installCrash(root);Snd.make(this); initFcm(); w.setFocusable(true); w.requestFocus();
        
        w.setDownloadListener(new DownloadListener() { public void onDownloadStart(String url, String ua, String cd, String mime, long len) { handleDownload(url, ua, cd, mime); } });

        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        
        s.setSupportZoom(false); s.setBuiltInZoomControls(false); s.setDisplayZoomControls(false);
        w.setWebViewClient(new WebViewClient() {
            
            @Override
            public void onPageFinished(WebView v, String u) {  v.evaluateJavascript(POLY, null); v.evaluateJavascript(ERRJS, null); v.evaluateJavascript(HAPJS, null); pushToken(null); openChat(); v.evaluateJavascript(TTSJS, null); hideSplash(); }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) { if (r.isForMainFrame()) { lastUrl = r.getUrl().toString(); v.loadDataWithBaseURL("https://offline.local/", OFFLINE, "text/html", "utf-8", null); } }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fc != null) fc.onReceiveValue(null);
                fc = cb;
                camUri = null;
                try {
                    String[] types = p.getAcceptTypes();
                    boolean onlyMedia = types != null && types.length > 0, wantImg = false, wantVid = false;
                    if (types != null) for (String a : types) {
                        if (a != null && a.startsWith("image/")) wantImg = true;
                        else if (a != null && a.startsWith("video/")) wantVid = true;
                        else onlyMedia = false;
                    }
                    // photos and videos: open the gallery straight away (no storage permission needed)
                    if (onlyMedia && !p.isCaptureEnabled()) {
                        try {
                            boolean many = p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE;
                            String type = wantImg && wantVid ? "*/*" : wantVid ? "video/*" : "image/*";
                            Intent g;
                            if (Build.VERSION.SDK_INT >= 33) {
                                g = new Intent(MediaStore.ACTION_PICK_IMAGES);
                                if (!(wantImg && wantVid)) g.setType(type);
                                if (many) g.putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, Math.min(MediaStore.getPickImagesMaxLimit(), 50));
                            } else {
                                g = new Intent(Intent.ACTION_PICK, wantVid && !wantImg ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                                g.setType(type);
                                if (wantImg && wantVid) g.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
                                if (many) g.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                            }
                            startActivityForResult(g, 77);
                            return true;
                        } catch (Exception e) {}
                    }
                    Intent content = p.createIntent();
                    boolean img = false;
                    String[] ac = p.getAcceptTypes();
                    if (ac != null) for (String a : ac) if (a != null && a.startsWith("image")) img = true;
                    Intent cam = null;
                    boolean camOk = (Build.VERSION.SDK_INT < 23 || checkSelfPermission("android.permission.CAMERA") == android.content.pm.PackageManager.PERMISSION_GRANTED);
                    if (img && camOk) {
                        try {
                            ContentValues cv = new ContentValues();
                            cv.put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_" + System.currentTimeMillis() + ".jpg");
                            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                            camUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                            if (camUri != null) {
                                cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                                cam.putExtra(MediaStore.EXTRA_OUTPUT, camUri);
                                cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            }
                        } catch (Exception e) { cam = null; camUri = null; }
                    }
                    Intent go;
                    if (p.isCaptureEnabled() && cam != null) go = cam;
                    else {
                        go = Intent.createChooser(content, "Choose");
                        if (cam != null) go.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cam});
                    }
                    startActivityForResult(go, 77);
                }
                catch (Exception e) {
                    try { startActivityForResult(p.createIntent(), 77); }
                    catch (Exception e2) { fc = null; return false; }
                }
                return true;
            }
            @Override
            public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(new Runnable() { public void run() {
                    java.util.ArrayList<String> need = new java.util.ArrayList<String>();
                    for (String res : r.getResources()) {
                        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)) need.add("android.permission.CAMERA");
                        else if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)) need.add("android.permission.RECORD_AUDIO");
                    }
                    java.util.ArrayList<String> miss = new java.util.ArrayList<String>();
                    if (Build.VERSION.SDK_INT >= 23) for (String n : need) if (checkSelfPermission(n) != android.content.pm.PackageManager.PERMISSION_GRANTED) miss.add(n);
                    if (miss.isEmpty()) { r.grant(r.getResources()); return; }
                    if (pendingPR != null) pendingPR.deny();
                    pendingPR = r;
                    requestPermissions(miss.toArray(new String[0]), 3);
                } });
            }
            @Override
            public void onGeolocationPermissionsShowPrompt(String o, GeolocationPermissions.Callback cb) {
                cb.invoke(o, true, false);
            }
        });
        initTts();
        String[] need = new String[]{"android.permission.CAMERA","android.permission.RECORD_AUDIO","android.permission.ACCESS_FINE_LOCATION","android.permission.POST_NOTIFICATIONS","android.permission.READ_EXTERNAL_STORAGE","android.permission.WRITE_EXTERNAL_STORAGE","android.permission.READ_MEDIA_IMAGES","android.permission.READ_MEDIA_VIDEO","android.permission.READ_MEDIA_AUDIO"};
        if (need.length > 0 && Build.VERSION.SDK_INT >= 23) requestPermissions(need, 1);
        
        w.loadUrl("file:///android_asset/index.html");
    }

    void checkUpdate(final String u) {
        new Thread(new Runnable() { public void run() { try {
            java.net.HttpURLConnection hc = (java.net.HttpURLConnection) new java.net.URL(u).openConnection();
            hc.setConnectTimeout(8000); hc.setReadTimeout(8000);
            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(hc.getInputStream()));
            StringBuilder sb = new StringBuilder(); String ln; while ((ln = br.readLine()) != null) sb.append(ln); br.close();
            final org.json.JSONObject jo = new org.json.JSONObject(sb.toString());
            int cur = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
            if (jo.optInt("version", 0) > cur) runOnUiThread(new Runnable() { public void run() { try {
                new android.app.AlertDialog.Builder(MainActivity.this).setTitle("Update available").setMessage(jo.optString("msg", "A new version is ready."))
                    .setPositiveButton("Update", new android.content.DialogInterface.OnClickListener() { public void onClick(android.content.DialogInterface dlg, int which) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(jo.optString("url")))); } })
                    .setNegativeButton("Later", null).show();
            } catch (Exception e) {} } });
        } catch (Exception e) {} } }).start();
    }

    void hideSplash() {
        long d = Math.max(0, 0 - (SystemClock.uptimeMillis() - t0));
        sp.postDelayed(new Runnable() {
            public void run() {
                sp.animate().alpha(0f).setDuration(0).withEndAction(new Runnable() {
                    public void run() { sp.setVisibility(View.GONE); }
                });
            }
        }, d);
    }

    @Override
    public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) w.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    void googleDone(String token, String err) { w.evaluateJavascript("window.anshifyGoogle&&window.anshifyGoogle(" + org.json.JSONObject.quote(token) + "," + org.json.JSONObject.quote(err) + ")", null); }
    String sha1() { try { byte[] h = java.security.MessageDigest.getInstance("SHA-1").digest(getPackageManager().getPackageInfo(getPackageName(), 64).signatures[0].toByteArray()); StringBuilder s = new StringBuilder(); for (byte x : h) s.append(String.format("%02X:", x & 255)); return s.substring(0, s.length() - 1); } catch (Exception e) { return "unknown"; } }
    @Override
    protected void onActivityResult(int rq, int rs, Intent d) {
        super.onActivityResult(rq, rs, d);
        if (rq == 9101) { try { googleDone(com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(d).getResult(com.google.android.gms.common.api.ApiException.class).getIdToken(), ""); }
            catch (com.google.android.gms.common.api.ApiException e) { googleDone("", e.getStatusCode() == 10 ? "Add this SHA-1 in Firebase for " + getPackageName() + ": " + sha1() : "Google login failed (" + e.getStatusCode() + ")."); } }
        if (rq == 77 && fc != null) {
            Uri[] res = null;
            if (rs == RESULT_OK) {
                boolean none = d == null || (d.getData() == null && d.getClipData() == null);
                if (none && camUri != null) res = new Uri[]{camUri};
                else if (d != null && d.getClipData() != null) {
                    res = new Uri[d.getClipData().getItemCount()];
                    for (int k = 0; k < res.length; k++) res[k] = d.getClipData().getItemAt(k).getUri();
                }
                else res = WebChromeClient.FileChooserParams.parseResult(rs, d);
                if (res != null && camUri != null && !(res.length == 1 && camUri.equals(res[0]))) { try { getContentResolver().delete(camUri, null, null); } catch (Exception e) {} }
            } else if (camUri != null) { try { getContentResolver().delete(camUri, null, null); } catch (Exception e) {} }
            fc.onReceiveValue(res); fc = null; camUri = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (w.canGoBack()) { w.goBack(); return; }
        long now = SystemClock.uptimeMillis(); if (now - lastBack < 2000) super.onBackPressed(); else { lastBack = now; Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show(); }
    }

    void openChat() {
        Intent i = getIntent();
        String f = i == null ? null : i.getStringExtra("anshify_chat");
        if (f == null || !f.matches("[A-Za-z0-9_-]{1,64}")) return;
        i.removeExtra("anshify_chat");
        w.evaluateJavascript("window.anshifyOpenChat&&window.anshifyOpenChat('" + f + "')", null);
    }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); openChat(); }
    void toast(final String m) { runOnUiThread(new Runnable() { public void run() { Toast.makeText(MainActivity.this, m, Toast.LENGTH_SHORT).show(); } }); }

    void showNote(String title, String body) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 26) Snd.make(getApplicationContext());
            Intent in = new Intent(this, MainActivity.class);
            in.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(this, 0, in, Build.VERSION.SDK_INT >= 23 ? (PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT) : PendingIntent.FLAG_UPDATE_CURRENT);
            Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "anshify_edca5503") : new Notification.Builder(this);
            nb.setSmallIcon(android.R.drawable.stat_notify_chat).setContentTitle(title).setContentText(body).setAutoCancel(true).setContentIntent(pi);
            try { nb.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher)); } catch (Exception e) {}
            if (Build.VERSION.SDK_INT < 26) nb.setSound(Snd.uri(this));
            if (Build.VERSION.SDK_INT < 26) nb.setPriority(Notification.PRIORITY_HIGH);
            nm.notify((int) (System.currentTimeMillis() % 100000000), nb.build());
        } catch (Exception e) {}
    }

    void saveBytes(String name, String mime, byte[] data) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                OutputStream o = getContentResolver().openOutputStream(u);
                o.write(data); o.close();
            } else {
                File d = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                d.mkdirs();
                FileOutputStream o = new FileOutputStream(new File(d, name));
                o.write(data); o.close();
            }
            toast("Saved to Downloads: " + name);
        } catch (Exception e) { toast("Could not save file"); }
    }

    File partFile; OutputStream partOut; String partName, partMime;

    void beginSave(String name, String mime) {
        try {
            partName = name.replaceAll("[^A-Za-z0-9._-]", "_"); partMime = mime;
            partFile = new File(getCacheDir(), "save.part");
            partOut = new FileOutputStream(partFile);
        } catch (Exception e) { partOut = null; toast("Could not save file"); }
    }

    void chunkSave(String b64) {
        try { if (partOut != null) partOut.write(Base64.decode(b64, Base64.DEFAULT)); }
        catch (Exception e) { partOut = null; toast("Could not save file (storage full?)"); }
    }

    void endSave() {
        if (partOut == null) return;
        try {
            partOut.close(); partOut = null;
            java.io.InputStream in = new java.io.FileInputStream(partFile);
            OutputStream o;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, partName);
                cv.put(MediaStore.Downloads.MIME_TYPE, partMime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                o = getContentResolver().openOutputStream(getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv));
            } else {
                File d = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                d.mkdirs();
                o = new FileOutputStream(new File(d, partName));
            }
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
            o.close(); in.close(); partFile.delete();
            toast("Saved to Downloads: " + partName);
        } catch (Exception e) { toast("Could not save file"); }
    }

    void saveDataUrl(String name, String url) {
        try {
            int c = url.indexOf(',');
            String head = url.substring(5, c);
            String mime = head.split(";")[0];
            if (mime.length() == 0) mime = "application/octet-stream";
            byte[] data = head.contains("base64") ? Base64.decode(url.substring(c + 1), Base64.DEFAULT) : URLDecoder.decode(url.substring(c + 1), "UTF-8").getBytes("UTF-8");
            saveBytes(name, mime, data);
        } catch (Exception e) { toast("Could not save file"); }
    }

    void handleDownload(String url, String ua, String cd, String mime) {
        String name = URLUtil.guessFileName(url, cd, mime).replaceAll("[^A-Za-z0-9._-]", "_");
        try {
            if (url.startsWith("blob:")) {
                final String n = name;
                w.evaluateJavascript("(function(){var x=new XMLHttpRequest();x.open('GET','" + url + "',true);x.responseType='blob';x.onload=function(){var r=new FileReader();r.onloadend=function(){AnshifyApp.saveData('" + n + "',r.result)};r.readAsDataURL(x.response)};x.send()})()", null);
                return;
            }
            if (url.startsWith("data:")) { saveDataUrl(name, url); return; }
            DownloadManager.Request q = new DownloadManager.Request(Uri.parse(url));
            q.setMimeType(mime);
            q.addRequestHeader("User-Agent", ua);
            String ck = CookieManager.getInstance().getCookie(url);
            if (ck != null) q.addRequestHeader("cookie", ck);
            q.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            q.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            ((DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(q);
            toast("Downloading " + name);
        } catch (Exception e) { toast("Download failed"); }
    }

    Vibrator vib() { return (Vibrator) getSystemService(Context.VIBRATOR_SERVICE); }

    void buzz(long[] pat) {
        try {
            if (Build.VERSION.SDK_INT >= 26) vib().vibrate(android.os.VibrationEffect.createWaveform(pat, -1));
            else vib().vibrate(pat, -1);
        } catch (Exception e) {}
    }

    void doHaptic(String t) {
        long[] p = t.equals("heavy") ? new long[]{0, 60} : t.equals("success") ? new long[]{0, 20, 60, 20} : t.equals("error") ? new long[]{0, 50, 40, 50, 40, 50} : t.equals("select") ? new long[]{0, 8} : new long[]{0, 18};
        buzz(p);
    }

    void doRumble(long ms, double strength) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                for (int id : android.view.InputDevice.getDeviceIds()) {
                    android.view.InputDevice d = android.view.InputDevice.getDevice(id);
                    if (d != null && (d.getSources() & android.view.InputDevice.SOURCE_GAMEPAD) == android.view.InputDevice.SOURCE_GAMEPAD) {
                        Vibrator v = d.getVibratorManager().getDefaultVibrator();
                        if (v.hasVibrator()) { v.vibrate(android.os.VibrationEffect.createOneShot(ms, Math.max(1, Math.min(255, (int) (strength * 255))))); return; }
                    }
                }
            }
        } catch (Exception e) {}
        buzz(new long[]{0, ms});
    }

    void initFcm() {
        try {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("all");
            com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<String>() {
                public void onComplete(com.google.android.gms.tasks.Task<String> t) { if (t.isSuccessful() && t.getResult() != null) pushToken(t.getResult()); }
            });
        } catch (Exception e) {}
    }

    void pushToken(String t0) {
        final android.content.SharedPreferences sp1 = getSharedPreferences("anshify_fcm", 0);
        if (t0 != null) sp1.edit().putString("token", t0).apply();
        final String t = sp1.getString("token", "");
        if (t.length() == 0) return;
        runOnUiThread(new Runnable() { public void run() { try { w.evaluateJavascript("window.anshifyFcmToken='" + t + "';try{window.onAnshifyToken&&window.onAnshifyToken('" + t + "')}catch(e){}", null); } catch (Exception e) {} } });
    }

    void showReport(String title, final String text) {
        try {
            new android.app.AlertDialog.Builder(MainActivity.this).setTitle(title).setMessage(text)
                .setPositiveButton("Copy", new android.content.DialogInterface.OnClickListener() { public void onClick(android.content.DialogInterface d, int i) {
                    try { ((android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("report", text)); toast("Copied"); } catch (Exception e) {}
                } })
                .setNegativeButton("Close", null).show();
        } catch (Exception e) {}
    }

    void showErrors() {
        StringBuilder sb = new StringBuilder();
        for (String s : jsErrs) sb.append(s).append("\n\n");
        showReport("Errors in your app (" + jsErrs.size() + ")", sb.toString());
        jsErrs.clear();
        if (errBtn != null) errBtn.setVisibility(android.view.View.GONE);
    }

    void installCrash(FrameLayout root) {
        final android.content.SharedPreferences sp0 = getSharedPreferences("anshify_err", 0);
        final Thread.UncaughtExceptionHandler old = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    java.io.StringWriter sw = new java.io.StringWriter();
                    e.printStackTrace(new java.io.PrintWriter(sw));
                    sp0.edit().putString("crash", new java.util.Date() + "\n" + Build.MODEL + " / Android " + Build.VERSION.RELEASE + "\n\n" + sw).commit();
                } catch (Throwable x) {}
                if (old != null) old.uncaughtException(t, e); else System.exit(1);
            }
        });
        int s = (int) (44 * getResources().getDisplayMetrics().density);
        errBtn = new android.widget.TextView(this);
        errBtn.setText("!");
        errBtn.setTextColor(Color.WHITE);
        errBtn.setTextSize(20);
        errBtn.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        gd.setColor(Color.parseColor("#D32F2F"));
        errBtn.setBackground(gd);
        errBtn.setVisibility(android.view.View.GONE);
        errBtn.setOnClickListener(new android.view.View.OnClickListener() { public void onClick(android.view.View v) { showErrors(); } });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(s, s, android.view.Gravity.BOTTOM | android.view.Gravity.END);
        lp.setMargins(0, 0, s / 3, s * 2);
        root.addView(errBtn, lp);
        String cr = sp0.getString("crash", null);
        if (cr != null) { sp0.edit().remove("crash").commit(); showReport("The app crashed last time", cr); }
    }

    class Bridge {
        @JavascriptInterface public void jsError(final String m) { runOnUiThread(new Runnable() { public void run() {
            if (jsErrs.size() > 0 && jsErrs.get(jsErrs.size() - 1).equals(m)) return;
            if (jsErrs.size() >= 20) jsErrs.remove(0);
            jsErrs.add(m);
            if (errBtn != null) errBtn.setVisibility(android.view.View.VISIBLE);
        } }); }
        @JavascriptInterface public void showErrors() { runOnUiThread(new Runnable() { public void run() { MainActivity.this.showErrors(); } }); }
        @JavascriptInterface public void haptic(String t) { doHaptic(t); }
        @JavascriptInterface public void ttsSpeak(final String id, final String t, final String lang, final double rate, final double pitch) { runOnUiThread(new Runnable() { public void run() { speakNative(id, t, lang, rate, pitch); } }); }
        @JavascriptInterface public void ttsStop() { runOnUiThread(new Runnable() { public void run() { try { if (tts != null) tts.stop(); } catch (Exception e) {} } }); }
        @JavascriptInterface public String getFcmToken() { return getSharedPreferences("anshify_fcm", 0).getString("token", ""); }
        @JavascriptInterface public void vibratePattern(String s) { try { String[] a = s.split(","); long[] p = new long[a.length + 1]; for (int i = 0; i < a.length; i++) p[i + 1] = Math.max(0, Long.parseLong(a[i].trim())); buzz(p); } catch (Exception e) {} }
        @JavascriptInterface public void rumble(int ms, double strength) { doRumble(ms, strength); }
        @JavascriptInterface public void notify(final String t, final String b) { runOnUiThread(new Runnable() { public void run() { showNote(t, b); } }); }
        @JavascriptInterface public void notifyIn(final String t, final String b, int sec) { new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { public void run() { showNote(t, b); } }, sec * 1000L); }
        @JavascriptInterface public void toast(String m) { MainActivity.this.toast(m); }
        @JavascriptInterface public void share(final String s) { runOnUiThread(new Runnable() { public void run() { Intent i = new Intent(Intent.ACTION_SEND); i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT, s); startActivity(Intent.createChooser(i, "Share")); } }); }
        @JavascriptInterface public void vibrate(long ms) { try { ((Vibrator) getSystemService(Context.VIBRATOR_SERVICE)).vibrate(ms); } catch (Exception e) {} }
        @JavascriptInterface public void setSecure(final boolean on) { runOnUiThread(new Runnable() { public void run() { if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE); } }); }
        @JavascriptInterface public void keepAwake(final boolean on) { runOnUiThread(new Runnable() { public void run() { if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } }); }
        @JavascriptInterface public void saveData(String name, String dataUrl) { saveDataUrl(name, dataUrl); }
        @JavascriptInterface public void saveBegin(String name, String mime) { beginSave(name, mime); }
        @JavascriptInterface public void saveChunk(String b64) { chunkSave(b64); }
        @JavascriptInterface public void saveEnd() { endSave(); }
        @JavascriptInterface public void retry() { runOnUiThread(new Runnable() { public void run() { if (lastUrl.length() > 0) w.loadUrl(lastUrl); else w.reload(); } }); }
        @JavascriptInterface public void googleSignIn(final String cid) { runOnUiThread(new Runnable() { public void run() { try {
            final com.google.android.gms.auth.api.signin.GoogleSignInClient gc = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(MainActivity.this, new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).requestIdToken(cid).requestEmail().build());
            gc.signOut().addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<Void>() { public void onComplete(com.google.android.gms.tasks.Task<Void> t) { startActivityForResult(gc.getSignInIntent(), 9101); } });
        } catch (Exception e) { googleDone("", "Google login is not available on this phone."); } } }); }
        @JavascriptInterface public void exit() { runOnUiThread(new Runnable() { public void run() { finish(); } }); }
    }

    @Override
    public void onRequestPermissionsResult(int rc, String[] perms, int[] res) {
        super.onRequestPermissionsResult(rc, perms, res);
        if (rc == 3 && pendingPR != null) {
            boolean ok = res.length > 0;
            for (int g : res) if (g != android.content.pm.PackageManager.PERMISSION_GRANTED) ok = false;
            if (ok) pendingPR.grant(pendingPR.getResources()); else pendingPR.deny();
            pendingPR = null;
        }
    }
    void ttsEvt(final String id, final String type, final String err) {
        runOnUiThread(new Runnable() { public void run() { try { w.evaluateJavascript("window.__anshTTSEvt&&window.__anshTTSEvt('" + id + "','" + type + "','" + err + "')", null); } catch (Exception e) {} } });
    }
    void initTts() {
        try {
            tts = new android.speech.tts.TextToSpeech(this, new android.speech.tts.TextToSpeech.OnInitListener() {
                public void onInit(int st) {
                    ttsReady = (st == android.speech.tts.TextToSpeech.SUCCESS);
                    if (!ttsReady || tts == null) return;
                    tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                        public void onStart(String id) { if (id.endsWith("~0") || id.indexOf('~') < 0) ttsEvt(id.indexOf('~') > 0 ? id.substring(0, id.indexOf('~')) : id, "start", ""); }
                        public void onDone(String id) { if (id.indexOf('~') < 0) ttsEvt(id, "end", ""); }
                        public void onError(String id) { ttsEvt(id.indexOf('~') > 0 ? id.substring(0, id.indexOf('~')) : id, "error", "synthesis-failed"); }
                    });
                }
            });
        } catch (Exception e) {}
    }
    void speakNative(String id, String t, String lang, double rate, double pitch) {
        if (tts == null || !ttsReady) { ttsEvt(id, "error", "synthesis-unavailable"); return; }
        try {
            if (lang != null && lang.length() > 0) {
                java.util.Locale l = java.util.Locale.forLanguageTag(lang);
                if (tts.isLanguageAvailable(l) >= 0) tts.setLanguage(l);
            }
            tts.setSpeechRate((float) rate);
            tts.setPitch((float) pitch);
            if (t == null || t.trim().length() == 0) { ttsEvt(id, "end", ""); return; }
            java.util.ArrayList<String> parts = new java.util.ArrayList<String>();
            int i = 0;
            while (i < t.length()) {
                int e = Math.min(t.length(), i + 3500);
                if (e < t.length()) { int sp = t.lastIndexOf(' ', e); if (sp > i + 500) e = sp; }
                parts.add(t.substring(i, e)); i = e;
            }
            for (int k = 0; k < parts.size(); k++) {
                String uid = (k == parts.size() - 1) ? id : (id + "~" + k);
                if (parts.size() > 1 && k == parts.size() - 1) uid = id;
                tts.speak(parts.get(k), android.speech.tts.TextToSpeech.QUEUE_ADD, null, uid);
            }
        } catch (Exception e) { ttsEvt(id, "error", "synthesis-failed"); }
    }
    @Override protected void onDestroy() { try { if (tts != null) { tts.stop(); tts.shutdown(); } } catch (Exception e) {} super.onDestroy(); }
    @Override protected void onPause() { super.onPause(); w.onPause(); }
    @Override protected void onResume() { super.onResume(); w.onResume();  }
}
