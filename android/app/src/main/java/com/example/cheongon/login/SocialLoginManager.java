package com.example.cheongon.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.android.material.snackbar.Snackbar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.Main;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


final class SocialLoginManager {
    private static final String TAG = "SocialLogin";
    private final AppCompatActivity activity;

    SocialLoginManager(AppCompatActivity activity) {
        this.activity = activity;
    }

    void loginWithGoogle() {
        String clientId = activity.getString(R.string.google_web_client_id);
        if (!requireConfig(clientId, "GOOGLE_WEB_CLIENT_ID")) return;

        GetSignInWithGoogleOption option = new GetSignInWithGoogleOption.Builder(clientId).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build();
        CredentialManager.create(activity).getCredentialAsync(
                activity, request, null, ContextCompat.getMainExecutor(activity),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override public void onResult(GetCredentialResponse result) {
                        Credential credential = result.getCredential();
                        if (credential instanceof CustomCredential
                                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                .equals(credential.getType())) {
                            try {
                                GoogleIdTokenCredential google = GoogleIdTokenCredential
                                        .createFrom(credential.getData());
                                authenticateServer("google", "id_token", google.getIdToken());
                            } catch (Exception error) {
                                showError("Google 인증 정보를 읽지 못했습니다.", error);
                            }
                        } else {
                            showError("지원하지 않는 Google 인증 형식입니다.", null);
                        }
                    }

                    @Override public void onError(@NonNull GetCredentialException error) {
                        showError("Google 로그인이 취소되었거나 실패했습니다.", error);
                    }
                });
    }

    private void authenticateServer(String provider, String tokenKey, String token) {
        Map<String, String> body = new HashMap<>();
        body.put("provider", provider);
        body.put(tokenKey, token);
        ApiClient.getClient().create(ApiService.class).socialLogin(body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(Call<Map<String, Object>> call,
                                                     Response<Map<String, Object>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showError("소셜 로그인 서버 처리에 실패했습니다. (" + response.code() + ")", null);
                            return;
                        }
                        if (Boolean.TRUE.equals(response.body().get("signup_required"))) {
                            Intent intent = new Intent(activity, GoogleSignupActivity.class);
                            intent.putExtra("id_token", token);
                            intent.putExtra("email", stringValue(response.body().get("email")));
                            activity.startActivity(intent);
                            return;
                        }
                        saveSession(response.body(), false);
                    }

                    @Override public void onFailure(Call<Map<String, Object>> call, Throwable error) {
                        showError("서버 연결에 실패했습니다.", error);
                    }
                });
    }

    @SuppressWarnings("unchecked")
    void saveSession(Map<String, Object> body, boolean mockLogin) {
        Object value = body.get("user");
        if (!(value instanceof Map)) {
            showError("서버 응답에 사용자 정보가 없습니다.", null);
            return;
        }
        Map<String, Object> user = (Map<String, Object>) value;
        Number id = user.get("id") instanceof Number ? (Number) user.get("id") : null;
        if (id == null) {
            showError("서버 응답의 사용자 ID가 올바르지 않습니다.", null);
            return;
        }

        SharedPreferences.Editor editor = activity
                .getSharedPreferences("loginInfo", LoginActivity.MODE_PRIVATE).edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putBoolean("isMockSocialLogin", mockLogin);
        editor.putInt("id", id.intValue());
        editor.putInt("userId", id.intValue());
        editor.putString("userName", stringValue(user.get("user_id")));
        editor.putString("email", stringValue(user.get("email")));
        editor.putString("authProvider", "google");
        editor.putString("notificationToken", stringValue(user.get("notificationToken")));
        com.example.cheongon.mypage.NotificationSession.initialize(activity);
        editor.putString("accessToken", mockLogin ? "" : stringValue(user.get("access_token")));
        editor.apply();

        Snackbar.make(
                activity.findViewById(android.R.id.content),
                "청온에 오신 것을 환영합니다!",
                Snackbar.LENGTH_SHORT
        ).show();
        activity.startActivity(new Intent(activity, Main.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        activity.finish();
    }

    private boolean requireConfig(String value, String key) {
        if (!value.isEmpty()) return true;
        Snackbar.make(
                activity.findViewById(android.R.id.content),
                "local.properties에 " + key + " 값을 설정해주세요.",
                Snackbar.LENGTH_LONG
        ).show();
        return false;
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private void showError(String message, Throwable error) {
        if (error != null) Log.e(TAG, message, error);
        Snackbar.make(
                activity.findViewById(android.R.id.content),
                message,
                Snackbar.LENGTH_LONG
        ).show();
    }
}
