package com.shahil.harryai;

import android.os.Bundle;
import android.service.voice.VoiceInteractionService;

/**
 * System-managed entry point for HARRY when the user selects it
 * as the device's digital assistant.
 *
 * Keep this service lightweight. The visual UI lives in the session service.
 */
public class HarryVoiceInteractionService extends VoiceInteractionService {
    @Override
    public void onReady() {
        super.onReady();
        // Android keeps the selected VoiceInteractionService available.
        // Hotword detection is intentionally not started here until the
        // device reports support for a compatible enrolled hotword model.
    }

    @Override
    public void onLaunchVoiceAssistFromKeyguard() {
        // Called by Android when the user invokes the assistant from Keyguard.
        showSession(new Bundle(), 0);
    }

    @Override
    public void onShowSessionFailed(Bundle args) {
        super.onShowSessionFailed(args);
    }
}
