package com.moi.overlay;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;

public class OverlayPlugin extends CordovaPlugin {

    private static final int REQ_OVERLAY = 9123;
    private static final int REQ_NOTIF = 9124;
    private static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";
    private CallbackContext pendingCallback;

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) {
        switch (action) {
            case "checkPermission":
                callbackContext.success(canDrawOverlays() ? 1 : 0);
                return true;

            case "requestPermission":
                pendingCallback = callbackContext;
                if (canDrawOverlays()) {
                    maybeRequestNotificationThenFinish();
                    return true;
                }
                Intent intent = new Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + cordova.getActivity().getPackageName())
                );
                cordova.setActivityResultCallback(this);
                cordova.getActivity().startActivityForResult(intent, REQ_OVERLAY);
                PluginResult r = new PluginResult(PluginResult.Status.NO_RESULT);
                r.setKeepCallback(true);
                callbackContext.sendPluginResult(r);
                return true;

            case "start":
                if (!canDrawOverlays()) {
                    callbackContext.error("permission_requise");
                    return true;
                }
                Intent startIntent = new Intent(cordova.getActivity(), OverlayService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    cordova.getActivity().startForegroundService(startIntent);
                } else {
                    cordova.getActivity().startService(startIntent);
                }
                callbackContext.success(1);
                return true;

            case "stop":
                cordova.getActivity().stopService(new Intent(cordova.getActivity(), OverlayService.class));
                callbackContext.success(1);
                return true;

            default:
                return false;
        }
    }

    private boolean canDrawOverlays() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(cordova.getActivity());
        }
        return true;
    }

    private boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return cordova.getActivity().checkSelfPermission(POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void maybeRequestNotificationThenFinish() {
        if (!hasNotificationPermission()) {
            cordova.requestPermission(this, REQ_NOTIF, POST_NOTIFICATIONS);
        } else {
            finishPending();
        }
    }

    private void finishPending() {
        if (pendingCallback != null) {
            pendingCallback.success(canDrawOverlays() ? 1 : 0);
            pendingCallback = null;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_OVERLAY) {
            maybeRequestNotificationThenFinish();
        }
    }

    @Override
    public void onRequestPermissionResult(int requestCode, String[] permissions, int[] grantResults) throws JSONException {
        if (requestCode == REQ_NOTIF) {
            finishPending();
        }
    }
}
