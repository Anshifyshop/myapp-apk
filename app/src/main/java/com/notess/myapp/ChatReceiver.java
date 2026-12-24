package com.notess.myapp;

import android.app.RemoteInput;
import android.content.*;
import android.os.Bundle;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

public class ChatReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(final Context c, final Intent in) {
        final String from = in.getStringExtra("from"), me = in.getStringExtra("me"), db = in.getStringExtra("db");
        final String act = in.getAction();
        if (from == null || me == null || db == null || act == null) return;
        if (act.startsWith("mute.")) {
            Chat.prefs(c).edit().putLong("mute_" + from, System.currentTimeMillis() + 3600000L).apply();
            Chat.clear(c, from);
            return;
        }
        Bundle r = RemoteInput.getResultsFromIntent(in);
        final CharSequence typed = r == null ? null : r.getCharSequence("reply");
        final PendingResult done = goAsync();
        new Thread(new Runnable() { public void run() {
            try {
                if (act.startsWith("read.")) {
                    http("PUT", db + "/dmMeta/" + me + "/" + from + "/n.json", "0");
                    seen(db, me, from);
                    Chat.clear(c, from);
                } else if (typed != null && typed.toString().trim().length() > 0) {
                    String text = typed.toString().trim();
                    if (text.length() > 1000) text = text.substring(0, 1000);
                    try { send(db, me, from, text, in.getStringExtra("push")); Chat.add(c, from, text, true); try { seen(db, me, from); } catch (Exception e) {} }
                    catch (Exception e) { Chat.add(c, from, "Not sent: " + text, true); }
                    Chat.show(c, in, true);
                }
            } catch (Exception e) {
            } finally { done.finish(); }
        } }).start();
    }

    static void seen(String db, String me, String to) throws Exception {
        String pair = me.compareTo(to) < 0 ? me + "_" + to : to + "_" + me;
        http("PUT", db + "/dm/" + pair + "/seen/" + me + ".json", "{\".sv\":\"timestamp\"}");
    }

    static void send(String db, String me, String to, String text, String push) throws Exception {
        String pair = me.compareTo(to) < 0 ? me + "_" + to : to + "_" + me;
        String block = http("GET", db + "/dm/" + pair + "/block.json", null);
        if (!"null".equals(block)) {
            JSONObject b = new JSONObject(block);
            if (b.optBoolean(me) || b.optBoolean(to)) throw new Exception("blocked");
        }
        String friend = http("GET", db + "/friends/" + me + "/" + to + ".json", null);
        if ("null".equals(friend) || "false".equals(friend)) throw new Exception("not friends");
        String id = pushId();
        JSONObject ts = new JSONObject().put(".sv", "timestamp");
        JSONObject up = new JSONObject();
        up.put("dm/" + pair + "/m/" + id, new JSONObject().put("f", me).put("ts", ts).put("t", text));
        String last = text.length() > 60 ? text.substring(0, 60) : text;
        String a = "dmMeta/" + to + "/" + me + "/", mine = "dmMeta/" + me + "/" + to + "/";
        up.put(a + "n", new JSONObject().put(".sv", new JSONObject().put("increment", 1)));
        up.put(mine + "n", 0);
        for (String p : new String[]{a, mine}) { up.put(p + "last", last); up.put(p + "ts", ts); up.put(p + "from", me); }
        http("PATCH", db + "/.json", up.toString());
        if (push != null && push.startsWith("https://")) {
            try { http("POST", push, new JSONObject().put("from", me).put("to", to).put("id", id).toString()); } catch (Exception e) {}
        }
    }

    static String pushId() {
        String abc = "-0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz";
        char[] out = new char[20];
        long now = System.currentTimeMillis();
        for (int i = 7; i >= 0; i--) { out[i] = abc.charAt((int) (now % 64)); now /= 64; }
        java.util.Random rnd = new java.security.SecureRandom();
        for (int i = 8; i < 20; i++) out[i] = abc.charAt(rnd.nextInt(64));
        return new String(out);
    }

    static String http(String method, String url, String body) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(4000); h.setReadTimeout(4000);
        if ("PATCH".equals(method)) { h.setRequestMethod("POST"); h.setRequestProperty("X-HTTP-Method-Override", "PATCH"); }
        else h.setRequestMethod(method);
        if (body != null) {
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/json");
            OutputStream o = h.getOutputStream(); o.write(body.getBytes("UTF-8")); o.close();
        }
        if (h.getResponseCode() >= 300) throw new IOException("HTTP " + h.getResponseCode());
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
        StringBuilder s = new StringBuilder();
        for (String l = r.readLine(); l != null; l = r.readLine()) s.append(l);
        r.close();
        return s.toString().trim();
    }
}
