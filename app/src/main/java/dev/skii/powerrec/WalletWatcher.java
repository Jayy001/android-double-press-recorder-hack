package dev.skii.powerrec;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.provider.MediaStore;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

// Double-press -> SystemUI opens WalletActivity -> we open Pixel Recorder's record screen and click Record (or Stop).
public class WalletWatcher extends AccessibilityService {
    private static final String RECORDER = "com.google.android.apps.recorder";
    private long last, pendingUntil;

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        CharSequence pkg = e.getPackageName(), cls = e.getClassName();
        long now = System.currentTimeMillis();
        if (cls != null && cls.toString().endsWith("WalletActivity") && now - last > 3000) {
            last = now;
            pendingUntil = now + 6000;
            try {
                startActivity(new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (RuntimeException ex) { Log.e("PowerRec", "launch failed", ex); pendingUntil = 0; }
        } else if (pendingUntil > now && RECORDER.contentEquals(String.valueOf(pkg))) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null && (click(root, "Stop") || click(root, "Record"))) pendingUntil = 0;
        }
    }

    // Clicks the first enabled node labelled exactly `label`, or its clickable ancestor.
    private boolean click(AccessibilityNodeInfo root, String label) {
        List<AccessibilityNodeInfo> hits = root.findAccessibilityNodeInfosByText(label);
        for (AccessibilityNodeInfo n : hits) {
            if (!label.contentEquals(String.valueOf(n.getText())) || !n.isEnabled()) continue;
            for (AccessibilityNodeInfo p = n; p != null; p = p.getParent())
                if (p.isClickable()) { Log.d("PowerRec", "clicked " + label); return p.performAction(AccessibilityNodeInfo.ACTION_CLICK); }
        }
        return false;
    }

    @Override public void onInterrupt() {}
}
