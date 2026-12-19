package ir.bladeflow.vault;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.JSObject;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "VaultShare")
public class VaultSharePlugin extends Plugin {

    @PluginMethod
    public void getPendingSharedText(PluginCall call) {
        JSObject result = new JSObject();

        String sharedText = MainActivity.consumeSharedText();

        result.put("text", sharedText);

        call.resolve(result);
    }
}