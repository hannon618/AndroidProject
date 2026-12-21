package com.tiri.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class ServerManager {

    private static final String SERVER =
        "https://handsaw-trombone-mama.ngrok-free.dev";

    private static final String PREFS = "zakharef_device";
    private static final String KEY_ALIAS = "ZakharefDeviceKey";

    public static void connect(Context context) {
        Context app = context.getApplicationContext();

        new Thread(() -> {
            String message;

            try {
                SharedPreferences prefs =
                    app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

                String savedId = prefs.getString("device_id", null);
                String savedToken = prefs.getString("device_token", null);

                if (savedId == null && savedToken == null) {
                    JSONObject data = new JSONObject();
                    data.put("name", android.os.Build.MODEL);

                    JSONObject result = request(
                        "/devices/request", "POST", data, null, null
                    );

                    String id = result.getString("device_id");
                    String token = result.getString("device_token");

                    String encryptedId = encrypt(id);
                    String encryptedToken = encrypt(token);

                    prefs.edit()
                        .putString("device_id", encryptedId)
                        .putString("device_token", encryptedToken)
                        .commit();

                    message = "تم تسجيل هذا الهاتف بنجاح ✓";

                } else if (savedId != null && savedToken != null) {

                    String id = decrypt(savedId);
                    String token = decrypt(savedToken);

                    request(
                        "/devices/status", "GET", null, id, token
                    );

                    message = "الجهاز متصل وموثّق ✓";

                } else {
                    throw new Exception("بيانات الجهاز غير مكتملة");
                }

            } catch (Exception e) {
                message = "تعذر الاتصال أو التحقق من الجهاز";
            }

            String finalMessage = message;
            new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(app, finalMessage, Toast.LENGTH_LONG).show()
            );

        }).start();
    }

    private static JSONObject request(
        String path, String method, JSONObject body,
        String deviceId, String token
    ) throws Exception {

        HttpURLConnection conn = null;

        try {
            URL url = new URL(SERVER + path);
            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod(method);
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty(
                "ngrok-skip-browser-warning", "1"
            );
            conn.setRequestProperty("Accept", "application/json");

            if (deviceId != null) {
                conn.setRequestProperty("X-Device-ID", deviceId);
                conn.setRequestProperty("X-Device-Token", token);
            }

            if (body != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty(
                    "Content-Type", "application/json; charset=UTF-8"
                );

                try (OutputStream out = conn.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }

            int code = conn.getResponseCode();
            InputStream stream = code >= 200 && code < 300
                ? conn.getInputStream() : conn.getErrorStream();

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            if (stream != null) {
                byte[] bytes = new byte[4096];
                int count;
                while ((count = stream.read(bytes)) != -1) {
                    buffer.write(bytes, 0, count);
                }
                stream.close();
            }

            String response = buffer.toString("UTF-8");

            if (code < 200 || code >= 300) {
                throw new Exception("HTTP " + code + ": " + response);
            }

            return new JSONObject(response);

        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static SecretKey getKey() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);

        if (store.containsAlias(KEY_ALIAS)) {
            return ((SecretKey) store.getKey(KEY_ALIAS, null));
        }

        KeyGenerator generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        );

        generator.init(new KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setRandomizedEncryptionRequired(true)
            .build()
        );

        return generator.generateKey();
    }

    private static String encrypt(String value) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getKey());

        byte[] encrypted = cipher.doFinal(
            value.getBytes(StandardCharsets.UTF_8)
        );

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.write(cipher.getIV());
        output.write(encrypted);

        return Base64.encodeToString(
            output.toByteArray(), Base64.NO_WRAP
        );
    }

    private static String decrypt(String value) throws Exception {
        byte[] data = Base64.decode(value, Base64.NO_WRAP);

        byte[] iv = new byte[12];
        System.arraycopy(data, 0, iv, 0, 12);

        byte[] encrypted = new byte[data.length - 12];
        System.arraycopy(data, 12, encrypted, 0, encrypted.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(
            Cipher.DECRYPT_MODE,
            getKey(),
            new GCMParameterSpec(128, iv)
        );

        return new String(
            cipher.doFinal(encrypted), StandardCharsets.UTF_8
        );
    }
}
