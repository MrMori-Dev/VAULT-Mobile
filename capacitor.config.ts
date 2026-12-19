import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'ir.bladeflow.vault',
  appName: 'VAULT',
  webDir: 'dist',
  android: {
    allowMixedContent: false
  }
};

export default config;
