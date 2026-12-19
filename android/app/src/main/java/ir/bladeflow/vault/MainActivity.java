
package ir.bladeflow.vault;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;

import com.getcapacitor.BridgeActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class MainActivity extends BridgeActivity {

    private static final String TAG = "VAULT_SHARE";
    private static final Queue<String> pendingSharedTexts = new ArrayDeque<>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(VaultSharePlugin.class);
        registerPlugin(VaultVoicePlugin.class);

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

        if (!Intent.ACTION_SEND.equals(intent.getAction())) return;

        String type = intent.getType();

        Log.d(TAG, "Received MIME type: " + type);

        // حالت اول: اشتراک‌گذاری متن مستقیم
        String text = intent.getStringExtra(Intent.EXTRA_TEXT);

        if (text != null && !text.trim().isEmpty()) {
            enqueueSharedText(text.trim());
            notifySharedTextReceived();
            return;
        }

        // حالت دوم: اشتراک‌گذاری فایل
        Uri fileUri = intent.getParcelableExtra(Intent.EXTRA_STREAM);

        if (fileUri == null && intent.getClipData() != null
                && intent.getClipData().getItemCount() > 0) {
            fileUri = intent.getClipData().getItemAt(0).getUri();
        }

        if (fileUri != null) {

            String fileMimeType = getContentResolver().getType(fileUri);

            String mimeType = fileMimeType != null
                    ? fileMimeType
                    : type;

            Log.d(TAG, "Intent MIME: " + type);
            Log.d(TAG, "File MIME: " + mimeType);
            Log.d(TAG, "Shared URI: " + fileUri);

            boolean isTextFile =
                    mimeType != null &&
                    (
                        mimeType.startsWith("text/") ||
                        mimeType.equals("application/octet-stream")
                    );

            if (isTextFile) {
                readSharedTextFile(fileUri);
            } else {
                Log.w(TAG, "Unsupported shared file type: " + mimeType);
            }
        }
    }

    private void readSharedTextFile(Uri uri) {
        try (
            InputStream input = getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)
            )
        ) {
            if (input == null) {
                Log.e(TAG, "Unable to open shared file");
                return;
            }

            StringBuilder content = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                if (content.length() + line.length() > 2_000_000) {
                    Log.e(TAG, "Shared text file is too large");
                    return;
                }

                if (content.length() > 0) {
                    content.append('\n');
                }

                content.append(line);
            }

            String text = content.toString().trim();

            if (!text.isEmpty()) {
                enqueueSharedText(text);
                notifySharedTextReceived();
                Log.d(TAG, "Shared text file received successfully");
            }

        } catch (Exception error) {
            Log.e(TAG, "Error reading shared text file", error);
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
