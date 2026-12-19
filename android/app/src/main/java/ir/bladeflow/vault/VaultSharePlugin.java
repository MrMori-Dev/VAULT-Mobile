
package ir.bladeflow.vault;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.util.List;

@CapacitorPlugin(name = "VaultShare")
public class VaultSharePlugin extends Plugin {

    @PluginMethod
    public void getPendingSharedTexts(PluginCall call) {
        JSArray messages = new JSArray();

        List<String> sharedTexts = MainActivity.consumeSharedTexts();

        for (String text : sharedTexts) {
            messages.put(text);
        }

        JSObject result = new JSObject();
        result.put("messages", messages);

        call.resolve(result);
    }

    @PluginMethod
    public void getPendingSharedText(PluginCall call) {
        JSObject result = new JSObject();

        String sharedText = MainActivity.consumeSharedText();

        result.put("text", sharedText);

        call.resolve(result);
    }
}
