package com.reelblock.myapp;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BlockerService extends AccessibilityService {
    long lastBlock = 0, lastScan = 0, cacheAt = -100000;
    ArrayDeque<Long> recent = new ArrayDeque<Long>();
    Map<String, Long> cache = new HashMap<String, Long>();
    Set<String> ignore = new HashSet<String>();

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        ignore.addAll(Blk.homes(this));
        for (String s : new String[]{getPackageName(), "com.android.systemui", "com.android.settings", "com.android.packageinstaller", "com.google.android.packageinstaller", "com.android.dialer", "com.google.android.dialer", "com.android.phone", "com.android.emergency"}) ignore.add(s);
    }

    Map<String, Long> usageToday() {
        long now = SystemClock.uptimeMillis();
        if (now - cacheAt > 8000) {
            cacheAt = now;
            cache = Blk.hasUsage(this) ? Blk.usage(this, Blk.dayStart(0), System.currentTimeMillis()) : new HashMap<String, Long>();
        }
        return cache;
    }

    boolean shortLimitReached() {
        int lim = Blk.shortLimit(this);
        if (lim <= 0) return false;
        Map<String, Long> u = usageToday();
        long s = 0;
        for (String[] t : Blk.T) { Long v = u.get(t[0]); if (v != null) s += v; }
        return s >= lim * 60000L;
    }

    boolean isTop(String pkg) {
        AccessibilityNodeInfo r = getRootInActiveWindow();
        return r != null && r.getPackageName() != null && pkg.equals(r.getPackageName().toString());
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent ev) {
        if (ev == null || ev.getPackageName() == null) return;
        String pkg = ev.getPackageName().toString();
        if (ignore.contains(pkg)) return;
        long now = SystemClock.uptimeMillis();
        if (now - lastBlock < 1200 || now - lastScan < 250) return;
        lastScan = now;

        int lim = Blk.appLimit(this, pkg);
        if (lim > 0) {
            Long u = usageToday().get(pkg);
            if (u != null && u >= lim * 60000L && isTop(pkg)) {
                showBlock(pkg, "You have used your " + Blk.fmtLimit(lim) + " limit for today.");
                return;
            }
        }

        String[] t = Blk.find(pkg);
        if (t == null) return;
        int mode = Blk.mode(this, pkg);
        if (mode == 0) return;
        if (!t[3].equals("1")) mode = 2;
        if (shortLimitReached()) mode = 2;
        if (!isTop(pkg)) return;

        if (mode == 2) { showBlock(pkg, t[1] + " is blocked right now."); return; }
        if (isReels(getRootInActiveWindow(), t[4].split(","))) {
            recent.addLast(now);
            while (!recent.isEmpty() && now - recent.getFirst() > 6000) recent.removeFirst();
            lastBlock = now;
            performGlobalAction(recent.size() >= 3 ? GLOBAL_ACTION_HOME : GLOBAL_ACTION_BACK);
            Blk.incBlocked(this);
            Toast.makeText(this, t[2] + " blocked on " + t[1], Toast.LENGTH_SHORT).show();
        }
    }

    boolean isReels(AccessibilityNodeInfo root, String[] hints) {
        if (root == null || hints.length == 0 || hints[0].length() == 0) return false;
        ArrayDeque<AccessibilityNodeInfo> q = new ArrayDeque<AccessibilityNodeInfo>();
        q.addLast(root);
        int seen = 0;
        while (!q.isEmpty() && seen < 900) {
            AccessibilityNodeInfo n = q.removeFirst();
            seen++;
            String id = n.getViewIdResourceName();
            if (id != null && n.isVisibleToUser()) {
                for (String h : hints) if (id.contains(h)) return true;
            }
            for (int i = 0; i < n.getChildCount(); i++) {
                AccessibilityNodeInfo ch = n.getChild(i);
                if (ch != null) q.addLast(ch);
            }
        }
        return false;
    }

    void showBlock(String pkg, String msg) {
        lastBlock = SystemClock.uptimeMillis();
        Blk.incBlocked(this);
        String label = pkg;
        try { label = getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString(); } catch (Exception e) {}
        try {
            startActivity(new Intent(this, BlockActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("app", label).putExtra("msg", msg));
        } catch (Exception e) {
            performGlobalAction(GLOBAL_ACTION_HOME);
            Toast.makeText(this, label + ": " + msg, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onInterrupt() {}
}
