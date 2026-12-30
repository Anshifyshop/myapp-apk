package com.notess.myapp;

import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.Map;
import org.json.JSONArray;

public class Chat {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("anshify_chat", 0); }
    static boolean safe(String s) { return s != null && s.matches("[A-Za-z0-9_-]{1,64}"); }

    static void incoming(Context c, Map<String, String> d) {
        String from = d.get("sender") != null ? d.get("sender") : d.get("from"), me = d.get("to"), db = d.get("db");
        if (!safe(from) || !safe(me) || db == null || !db.startsWith("https://")) return;
        // the message reached this phone: sender gets a double tick even if it is never opened
        try {
            String pair = me.compareTo(from) < 0 ? me + "_" + from : from + "_" + me;
            ChatReceiver.http("PUT", db + "/dm/" + pair + "/got/" + me + ".json", "{\".sv\":\"timestamp\"}");
        } catch (Exception e) {}
        if (System.currentTimeMillis() < prefs(c).getLong("mute_" + from, 0)) return;
        Intent x = new Intent();
        x.putExtra("from", from); x.putExtra("me", me); x.putExtra("db", db);
        x.putExtra("push", d.get("push"));
        x.putExtra("name", d.get("name") == null ? "New message" : d.get("name"));
        add(c, from, d.get("body") == null ? "New message" : d.get("body"), false);
        show(c, x, false);
    }

    static void add(Context c, String from, String line, boolean mine) {
        try {
            JSONArray old = new JSONArray(prefs(c).getString("lines_" + from, "[]")), now = new JSONArray();
            for (int i = Math.max(0, old.length() - 5); i < old.length(); i++) now.put(old.get(i));
            now.put(new org.json.JSONObject().put("x", line).put("w", System.currentTimeMillis()).put("me", mine));
            prefs(c).edit().putString("lines_" + from, now.toString()).apply();
        } catch (Exception e) {}
    }

    static void clear(Context c, String from) {
        prefs(c).edit().remove("lines_" + from).apply();
        ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(from.hashCode());
    }

    static PendingIntent action(Context c, Intent x, String act, int n, boolean mutable) {
        Intent in = new Intent(c, ChatReceiver.class);
        in.putExtras(x); in.setAction(act + "." + x.getStringExtra("from"));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (mutable && Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
        if (!mutable && Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, x.getStringExtra("from").hashCode() + n, in, flags);
    }

    static void show(Context c, Intent x, boolean quiet) {
        String from = x.getStringExtra("from"), name = x.getStringExtra("name");
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) Snd.make(c);
        Intent open = new Intent(c, MainActivity.class);
        open.setAction("chat." + from);
        open.putExtra("anshify_chat", from);
        open.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, from.hashCode(), open, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification.InboxStyle box = new Notification.InboxStyle();
        String last = "";
        try {
            JSONArray a = new JSONArray(prefs(c).getString("lines_" + from, "[]"));
            for (int i = 0; i < a.length(); i++) { org.json.JSONObject o = a.optJSONObject(i); last = o == null ? a.getString(i) : (o.optBoolean("me") ? "You: " : "") + o.optString("x"); box.addLine(last); }
        } catch (Exception e) {}
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, "anshify_chat_edca5503") : new Notification.Builder(c);
        nb.setSmallIcon(android.R.drawable.stat_notify_chat).setContentTitle(name).setContentText(last).setStyle(box)
          .setContentIntent(pi).setAutoCancel(true).setOnlyAlertOnce(quiet);
        if (Build.VERSION.SDK_INT >= 24) {
            Notification.MessagingStyle talk = new Notification.MessagingStyle("You");
            try {
                JSONArray a = new JSONArray(prefs(c).getString("lines_" + from, "[]"));
                for (int i = 0; i < a.length(); i++) {
                    org.json.JSONObject o = a.optJSONObject(i);
                    if (o == null) talk.addMessage(a.getString(i), System.currentTimeMillis(), name);
                    else talk.addMessage(o.optString("x"), o.optLong("w"), o.optBoolean("me") ? null : name);
                }
            } catch (Exception e) {}
            nb.setStyle(talk);
        }
        if (Build.VERSION.SDK_INT < 26) nb.setSound(Snd.uri(c));
            if (Build.VERSION.SDK_INT < 26) nb.setPriority(Notification.PRIORITY_HIGH);
        if (Build.VERSION.SDK_INT >= 24) {
            RemoteInput ri = new RemoteInput.Builder("reply").setLabel("Message").build();
            nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_send, "Reply", action(c, x, "reply", 1, true)).addRemoteInput(ri).build());
        }
        nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_view, "Mark as read", action(c, x, "read", 2, false)).build());
        nb.addAction(new Notification.Action.Builder(android.R.drawable.ic_lock_silent_mode, "Mute 1 hour", action(c, x, "mute", 3, false)).build());
        nm.notify(from.hashCode(), nb.build());
    }
}
