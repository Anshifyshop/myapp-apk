package com.reelblock.myapp;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Process;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/** Reels/Shorts blocker + screen time helpers. Modes: 0 off, 1 Reels/Shorts only, 2 whole app. */
public class Blk {
    public static final String[][] T = {
        {"com.instagram.android", "Instagram", "Reels", "1", "clips_viewer,clips_tab_root"},
        {"com.google.android.youtube", "YouTube", "Shorts", "1", "reel_player_page_container,reel_watch_fragment_root,shorts_player,reel_recycler"},
        {"com.facebook.katana", "Facebook", "Reels", "1", "reels_viewer,fbreels,reel_viewer_fragment"},
        {"com.snapchat.android", "Snapchat", "Spotlight", "1", "spotlight"},
        {"com.zhiliaoapp.musically", "TikTok", "", "0", ""},
        {"com.ss.android.ugc.trill", "TikTok (Asia)", "", "0", ""},
        {"in.mohalla.video", "Moj", "", "0", ""},
        {"com.eterno.shortvideos", "Josh", "", "0", ""}
    };

    public static String[] find(String pkg) {
        for (String[] t : T) if (t[0].equals(pkg)) return t;
        return null;
    }

    static SharedPreferences sp(Context c) { return c.getSharedPreferences("reelblock", 0); }
    public static int mode(Context c, String p) { return sp(c).getInt("mode_" + p, 0); }
    public static void setMode(Context c, String p, int m) { sp(c).edit().putInt("mode_" + p, m).apply(); }
    public static int appLimit(Context c, String p) { return sp(c).getInt("applimit_" + p, 0); }
    public static void setAppLimit(Context c, String p, int m) { sp(c).edit().putInt("applimit_" + p, m).apply(); }
    public static int shortLimit(Context c) { return sp(c).getInt("limit_min", 0); }
    public static void setShortLimit(Context c, int m) { sp(c).edit().putInt("limit_min", m).apply(); }

    static String today() { return new java.text.SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()); }

    public static int blockedToday(Context c) {
        SharedPreferences s = sp(c);
        return today().equals(s.getString("blocked_day", "")) ? s.getInt("blocked_count", 0) : 0;
    }

    public static void incBlocked(Context c) {
        sp(c).edit().putString("blocked_day", today()).putInt("blocked_count", blockedToday(c) + 1).apply();
    }

    public static String fmtLimit(int min) {
        return (min >= 60 && min % 60 == 0) ? (min / 60) + "h" : min + "m";
    }

    public static boolean hasUsage(Context c) {
        try {
            AppOpsManager o = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
            return o.checkOpNoThrow("android:get_usage_stats", Process.myUid(), c.getPackageName()) == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) { return false; }
    }

    public static boolean accessibilityOn(Context c) {
        try {
            String s = android.provider.Settings.Secure.getString(c.getContentResolver(), "enabled_accessibility_services");
            return s != null && s.contains(c.getPackageName() + "/") && s.contains("BlockerService");
        } catch (Exception e) { return false; }
    }

    public static long dayStart(int ago) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DAY_OF_YEAR, -ago);
        return cal.getTimeInMillis();
    }

    /** Foreground time in ms per package between from and to, built from usage events. */
    @SuppressWarnings("deprecation")
    public static Map<String, Long> usage(Context c, long from, long to) {
        HashMap<String, Long> total = new HashMap<String, Long>();
        try {
            UsageStatsManager usm = (UsageStatsManager) c.getSystemService("usagestats");
            UsageEvents ev = usm.queryEvents(from, to);
            UsageEvents.Event e = new UsageEvents.Event();
            HashMap<String, Long> start = new HashMap<String, Long>();
            while (ev.hasNextEvent()) {
                ev.getNextEvent(e);
                String p = e.getPackageName();
                if (p == null) continue;
                int t = e.getEventType();
                if (t == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    if (!start.containsKey(p)) start.put(p, e.getTimeStamp());
                } else if (t == UsageEvents.Event.MOVE_TO_BACKGROUND) {
                    Long s = start.remove(p);
                    if (s != null) add(total, p, e.getTimeStamp() - s);
                } else if (t == 27) {
                    for (Map.Entry<String, Long> x : start.entrySet()) add(total, x.getKey(), e.getTimeStamp() - x.getValue());
                    start.clear();
                }
            }
            for (Map.Entry<String, Long> x : start.entrySet()) add(total, x.getKey(), to - x.getValue());
        } catch (Exception ex) {}
        return total;
    }

    static void add(Map<String, Long> m, String k, long v) {
        Long cur = m.get(k);
        m.put(k, (cur == null ? 0L : cur) + v);
    }

    public static long shortToday(Context c) {
        Map<String, Long> u = usage(c, dayStart(0), System.currentTimeMillis());
        long s = 0;
        for (String[] t : T) { Long v = u.get(t[0]); if (v != null) s += v; }
        return s;
    }

    static String label(PackageManager pm, String p) {
        try { return pm.getApplicationLabel(pm.getApplicationInfo(p, 0)).toString(); } catch (Exception e) { return p; }
    }

    static Set<String> homes(Context c) {
        HashSet<String> h = new HashSet<String>();
        try {
            for (ResolveInfo r : c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)) h.add(r.activityInfo.packageName);
        } catch (Exception e) {}
        return h;
    }

    static boolean keep(Context c, PackageManager pm, Set<String> homes, String p) {
        return !p.equals(c.getPackageName()) && !p.equals("com.android.systemui") && !homes.contains(p) && pm.getLaunchIntentForPackage(p) != null;
    }

    /** JSON: {days:[ms...oldest..today], todayTotal:ms, apps:[{pkg,name,today,period,limit}]} */
    public static String screenTime(Context c, int days) {
        try {
            PackageManager pm = c.getPackageManager();
            Set<String> homes = homes(c);
            if (days < 1) days = 1;
            if (days > 30) days = 30;
            long now = System.currentTimeMillis();
            JSONArray perDay = new JSONArray();
            HashMap<String, Long> period = new HashMap<String, Long>();
            HashMap<String, Long> today = new HashMap<String, Long>();
            for (int d = days - 1; d >= 0; d--) {
                long from = dayStart(d);
                long to = d == 0 ? now : dayStart(d - 1);
                long tot = 0;
                for (Map.Entry<String, Long> e : usage(c, from, to).entrySet()) {
                    if (!keep(c, pm, homes, e.getKey())) continue;
                    tot += e.getValue();
                    add(period, e.getKey(), e.getValue());
                    if (d == 0) today.put(e.getKey(), e.getValue());
                }
                perDay.put(tot);
            }
            ArrayList<Map.Entry<String, Long>> list = new ArrayList<Map.Entry<String, Long>>(period.entrySet());
            Collections.sort(list, new Comparator<Map.Entry<String, Long>>() {
                public int compare(Map.Entry<String, Long> a, Map.Entry<String, Long> b) { return Long.compare(b.getValue(), a.getValue()); }
            });
            JSONArray apps = new JSONArray();
            int n = 0;
            for (Map.Entry<String, Long> e : list) {
                if (n++ >= 40) break;
                JSONObject o = new JSONObject();
                Long t = today.get(e.getKey());
                o.put("pkg", e.getKey());
                o.put("name", label(pm, e.getKey()));
                o.put("today", t == null ? 0L : t.longValue());
                o.put("period", e.getValue().longValue());
                o.put("limit", appLimit(c, e.getKey()));
                apps.put(o);
            }
            long tt = 0;
            for (Long v : today.values()) tt += v;
            JSONObject out = new JSONObject();
            out.put("days", perDay);
            out.put("todayTotal", tt);
            out.put("apps", apps);
            return out.toString();
        } catch (Exception e) { return "{}"; }
    }

    /** JSON array of every launchable app: [{pkg,name}] sorted by name. */
    public static String listApps(Context c) {
        try {
            PackageManager pm = c.getPackageManager();
            HashSet<String> seen = new HashSet<String>();
            ArrayList<String[]> l = new ArrayList<String[]>();
            for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
                String p = r.activityInfo.packageName;
                if (p.equals(c.getPackageName()) || !seen.add(p)) continue;
                l.add(new String[]{p, label(pm, p)});
            }
            Collections.sort(l, new Comparator<String[]>() {
                public int compare(String[] a, String[] b) { return a[1].compareToIgnoreCase(b[1]); }
            });
            JSONArray out = new JSONArray();
            for (String[] x : l) out.put(new JSONObject().put("pkg", x[0]).put("name", x[1]));
            return out.toString();
        } catch (Exception e) { return "[]"; }
    }

    public static String status(Context c) {
        try {
            return new JSONObject().put("accessibility", accessibilityOn(c)).put("usage", hasUsage(c)).put("blockedToday", blockedToday(c)).toString();
        } catch (Exception e) { return "{}"; }
    }
}
