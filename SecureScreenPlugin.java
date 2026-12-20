package com.pofuduk.sohbet;

import android.app.Activity;
import android.view.WindowManager;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Tek gönderimli fotoğraf görüntüleyicisi açıkken FLAG_SECURE'u açar/kapatır. */
@CapacitorPlugin(name = "SecureScreen")
public class SecureScreenPlugin extends Plugin {

    private void setSecure(boolean on) {
        final Activity a = getActivity();
        if (a == null) return;
        a.runOnUiThread(() -> {
            if (on) a.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
            else a.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        });
    }

    @PluginMethod
    public void enable(PluginCall call) { setSecure(true); call.resolve(); }

    @PluginMethod
    public void disable(PluginCall call) { setSecure(false); call.resolve(); }

    // Sayfa yenilenirse veya uygulama kapanırsa bayrak asılı kalmasın.
    @Override public void load() { setSecure(false); }
    @Override protected void handleOnDestroy() { setSecure(false); }
}
