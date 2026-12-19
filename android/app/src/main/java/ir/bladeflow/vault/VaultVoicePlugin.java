
package ir.bladeflow.vault;
import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

import java.util.ArrayList;

@CapacitorPlugin(
    name = "VaultVoice",
    permissions = {
        @Permission(
            alias = "microphone",
            strings = { Manifest.permission.RECORD_AUDIO }
        )
    }
)
public class VaultVoicePlugin extends Plugin {

    private SpeechRecognizer speechRecognizer;
    private PluginCall activeCall;

    @PluginMethod
    public void startListening(PluginCall call) {

        if (!SpeechRecognizer.isRecognitionAvailable(getContext())) {
            call.reject("تشخیص گفتار روی این دستگاه در دسترس نیست.");
            return;
        }

        boolean hasPermission =
            ContextCompat.checkSelfPermission(
                getContext(),
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED;

        if (!hasPermission) {
            requestPermissionForAlias(
                "microphone",
                call,
                "microphonePermissionCallback"
            );
            return;
        }

        startRecognition(call);
    }

    @PermissionCallback
    private void microphonePermissionCallback(PluginCall call) {

        boolean hasPermission =
            ContextCompat.checkSelfPermission(
                getContext(),
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            startRecognition(call);
        } else {
            call.reject("مجوز میکروفون توسط اندروید تأیید نشد.");
        }
    }

    private void startRecognition(PluginCall call) {

        getActivity().runOnUiThread(() -> {

            try {
                destroyRecognizer();

                activeCall = call;

                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(getContext());

                speechRecognizer.setRecognitionListener(new RecognitionListener() {

                    @Override
                    public void onReadyForSpeech(Bundle params) {}

                    @Override
                    public void onBeginningOfSpeech() {}

                    @Override
                    public void onRmsChanged(float rmsdB) {}

                    @Override
                    public void onBufferReceived(byte[] buffer) {}

                    @Override
                    public void onEndOfSpeech() {}

                    @Override
                    public void onError(int error) {
                        finishWithError("خطا در تشخیص گفتار. کد: " + error);
                    }

                    @Override
                    public void onResults(Bundle results) {

                        ArrayList<String> matches =
                            results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);

                        if (matches == null || matches.isEmpty()) {
                            finishWithError("متنی تشخیص داده نشد.");
                            return;
                        }

                        JSObject response = new JSObject();
                        response.put("text", matches.get(0));
                        response.put("language", "fa-IR");

                        finishWithResult(response);
                    }

                    @Override
                    public void onPartialResults(Bundle partialResults) {}

                    @Override
                    public void onEvent(int eventType, Bundle params) {}
                });

                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                );

                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR");
                intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
                intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
                intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);

                speechRecognizer.startListening(intent);

            } catch (Exception error) {
                finishWithError(error.getMessage());
            }
        });
    }

    private void finishWithResult(JSObject result) {
        if (activeCall != null) {
            activeCall.resolve(result);
            activeCall = null;
        }

        destroyRecognizer();
    }

    private void finishWithError(String message) {
        if (activeCall != null) {
            activeCall.reject(message);
            activeCall = null;
        }

        destroyRecognizer();
    }

    private void destroyRecognizer() {
        if (speechRecognizer != null) {
            try {
                speechRecognizer.destroy();
            } catch (Exception ignored) {}

            speechRecognizer = null;
        }
    }

    @Override
    protected void handleOnDestroy() {
        destroyRecognizer();
        super.handleOnDestroy();
    }
}
