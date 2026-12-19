
package ir.bladeflow.vault;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;

import com.getcapacitor.BridgeActivity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class MainActivity extends BridgeActivity {

    private static final Queue<String> pendingSharedTexts = new ArrayDeque<>();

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

            if ("text/plain".equals(type)) {

                String text = intent.getStringExtra(Intent.EXTRA_TEXT);

                if (text != null && !text.trim().isEmpty()) {

                    enqueueSharedText(text.trim());

                    notifySharedTextReceived();
                }
            }
        }
    }

    private void notifySharedTextReceived() {
        if (getBridge() == null) return;

        getBridge().triggerJSEvent(
            "vaultSharedTextReceived",
            "window",
            "{}"
        );
    }

    public static synchronized void enqueueSharedText(String text) {
        if (text != null && !text.trim().isEmpty()) {
            pendingSharedTexts.offer(text.trim());
        }
    }

    public static synchronized List<String> consumeSharedTexts() {
        List<String> messages = new ArrayList<>();

        while (!pendingSharedTexts.isEmpty()) {
            messages.add(pendingSharedTexts.poll());
        }

        return messages;
    }

    public static synchronized String consumeSharedText() {
        return pendingSharedTexts.poll();
    }
}
