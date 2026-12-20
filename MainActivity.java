package com.pofuduk.sohbet;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(SecureScreenPlugin.class);   // super.onCreate'ten ÖNCE
        super.onCreate(savedInstanceState);
    }
}
