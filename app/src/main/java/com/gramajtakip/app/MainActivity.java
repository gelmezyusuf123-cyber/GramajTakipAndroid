
package com.gramajtakip.app;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Base64;

public class MainActivity extends Activity {

    private WebView web;
    private SpeechRecognizer recognizer;
    private boolean listening = false;
    private boolean recognitionRunning = false;

    private static final int MIC_PERMISSION = 41;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());

        web.addJavascriptInterface(new VoiceBridge(), "AndroidVoice");

        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private class VoiceBridge {

        @JavascriptInterface
        public void startListening() {
            runOnUiThread(() -> {

                if (listening) return;

                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(
                            new String[]{Manifest.permission.RECORD_AUDIO},
                            MIC_PERMISSION
                    );
                    return;
                }

                beginRecognition();
            });
        }

        @JavascriptInterface
        public void stopListening() {
            runOnUiThread(() -> {
                listening = false;
                recognitionRunning = false;

                if (recognizer != null) {
                    try {
                        recognizer.cancel();
                    } catch (Exception ignored) {}
                }
            });
        }

        @JavascriptInterface
        public boolean saveExcelFile(String fileName, String base64Data) {
            try {

                String safeName = (fileName == null || fileName.trim().isEmpty())
                        ? "gramaj_olcum_raporlari.xlsx"
                        : fileName.replaceAll("[^a-zA-Z0-9._-]", "_");

                byte[] data = Base64.getDecoder().decode(base64Data);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                    values.put(MediaStore.Downloads.MIME_TYPE,
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                    values.put(MediaStore.Downloads.RELATIVE_PATH,
                            Environment.DIRECTORY_DOWNLOADS);
                    values.put(MediaStore.Downloads.IS_PENDING, 1);

                    Uri uri = getContentResolver().insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

                    if (uri == null) throw new Exception("Dosya kaydı başlatılamadı");

                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new Exception("Dosya açılamadı");
                        out.write(data);
                    }

                    ContentValues done = new ContentValues();
                    done.put(MediaStore.Downloads.IS_PENDING, 0);
                    getContentResolver().update(uri, done, null, null);

                } else {

                    File folder = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);

                    if (folder == null) throw new Exception("İndirme klasörü bulunamadı");

                    if (!folder.exists() && !folder.mkdirs()) {
                        throw new Exception("İndirme klasörü oluşturulamadı");
                    }

                    try (FileOutputStream out =
                                 new FileOutputStream(new File(folder, safeName))) {
                        out.write(data);
                    }
                }

                runOnUiThread(() -> Toast.makeText(
                        MainActivity.this,
                        "Excel İndirilenler klasörüne kaydedildi",
                        Toast.LENGTH_LONG
                ).show());

                return true;

            } catch (Exception e) {

                runOnUiThread(() -> Toast.makeText(
                        MainActivity.this,
                        "Excel kaydedilemedi: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());

                return false;
            }
        }
    }

    private void beginRecognition() {

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            sendError("Bu cihazda Android ses tanıma hizmeti bulunamadı.");
            return;
        }

        listening = true;

        if (recognizer == null) {

            recognizer = SpeechRecognizer.createSpeechRecognizer(this);

            recognizer.setRecognitionListener(new RecognitionListener() {

                @Override
                public void onResults(Bundle results) {

                    recognitionRunning = false;

                    ArrayList<String> matches =
                            results.getStringArrayList(
                                    SpeechRecognizer.RESULTS_RECOGNITION);

                    if (matches != null && !matches.isEmpty()) {
                        sendResult(matches.get(0));
                    }

                    restartIfNeeded();
                }

                @Override
                public void onError(int error) {
                    recognitionRunning = false;
                    restartIfNeeded();
                }

                @Override public void onReadyForSpeech(Bundle params) {}
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) {}
                @Override public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {}

                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }

        startRecognizer();
    }

    private void startRecognizer() {

        if (!listening || recognizer == null || recognitionRunning) return;

        recognitionRunning = true;

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "tr-TR");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);

        try {
            recognizer.startListening(intent);
        } catch (Exception e) {
            recognitionRunning = false;
            restartIfNeeded();
        }
    }

    private void restartIfNeeded() {

        if (listening) {
            web.postDelayed(() -> {
                if (listening && !recognitionRunning) {
                    startRecognizer();
                }
            }, 600);
        }
    }

    private void sendResult(String value) {

        final String safe = org.json.JSONObject.quote(value);

        web.post(() ->
                web.evaluateJavascript(
                        "window.onNativeSpeechResult && window.onNativeSpeechResult(" + safe + ");",
                        null
                )
        );
    }

    private void sendError(String value) {

        final String safe = org.json.JSONObject.quote(value);

        web.post(() ->
                web.evaluateJavascript(
                        "window.onNativeSpeechError && window.onNativeSpeechError(" + safe + ");",
                        null
                )
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] results) {

        super.onRequestPermissionsResult(requestCode, permissions, results);

        if (requestCode == MIC_PERMISSION) {

            if (results.length > 0 &&
                    results[0] == PackageManager.PERMISSION_GRANTED) {

                beginRecognition();

            } else {
                sendError("Sesli komut için mikrofon izni gerekli.");
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {

        listening = false;
        recognitionRunning = false;

        if (recognizer != null) {
            recognizer.destroy();
            recognizer = null;
        }

        if (web != null) web.destroy();

        super.onDestroy();
    }
}
