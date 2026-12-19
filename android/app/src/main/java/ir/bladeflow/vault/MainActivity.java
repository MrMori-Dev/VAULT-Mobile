package ir.bladeflow.vault;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static String pendingSharedText = null;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(VaultSharePlugin.class);

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        handleShareIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        setIntent(intent);

        handleShareIntent(intent);
    }

    private void handleShareIntent(Intent intent) {
        if (intent == null) return;

        if (Intent.ACTION_SEND.equals(intent.getAction())) {

            String type = intent.getType();

            if (type != null && type.equals("text/plain")) {
                String text = intent.getStringExtra(Intent.EXTRA_TEXT);

                if (text != null && !text.trim().isEmpty()) {
                    pendingSharedText = text.trim();
                }
            }
        }
    }

    public static synchronized String consumeSharedText() {
        String text = pendingSharedText;
        pendingSharedText = null;

        return text;
    }
}