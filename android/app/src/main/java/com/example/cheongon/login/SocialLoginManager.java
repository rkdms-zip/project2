package com.example.cheongon.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.BuildConfig;
import com.example.cheongon.R;
import com.example.cheongon.main.Main;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.kakao.sdk.auth.model.OAuthToken;
import com.kakao.sdk.user.UserApiClient;
import com.navercorp.nid.NaverIdLoginSDK;
import com.navercorp.nid.oauth.OAuthLoginCallback;

import java.util.HashMap;
import java.util.Map;

import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** 제공자 인증과 청온 서버의 가입/로그인을 한 곳에서 처리한다. */
final class SocialLoginManager {
    private static final String TAG = "SocialLogin";
    private final LoginActivity activity;

    SocialLoginManager(LoginActivity activity) {
        this.activity = activity;
    }

    void loginWithGoogle() {
        if (BuildConfig.SOCIAL_LOGIN_MOCK) {
            mockLogin("google", "Google 테스트 사용자");
            return;
        }
        String clientId = activity.getString(R.string.google_web_client_id);
        if (!requireConfig(clientId, "GOOGLE_WEB_CLIENT_ID")) return;

        GetSignInWithGoogleOption option = new GetSignInWithGoogleOption.Builder(clientId).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build();
        CredentialManager.create(activity).getCredentialAsync(
                activity, request, null, activity.getMainExecutor(),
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

    void loginWithNaver() {
        if (BuildConfig.SOCIAL_LOGIN_MOCK) {
            mockLogin("naver", "네이버 테스트 사용자");
            return;
        }
        if (!requireConfig(activity.getString(R.string.naver_client_id), "NAVER_CLIENT_ID")
                || !requireConfig(activity.getString(R.string.naver_client_secret), "NAVER_CLIENT_SECRET")) return;

        NaverIdLoginSDK.INSTANCE.authenticate(activity, new OAuthLoginCallback() {
            @Override public void onSuccess() {
                String token = NaverIdLoginSDK.INSTANCE.getAccessToken();
                if (token != null) authenticateServer("naver", "access_token", token);
                else showError("네이버 인증 토큰이 없습니다.", null);
            }

            @Override public void onFailure(int httpStatus, @NonNull String message) {
                showError("네이버 로그인에 실패했습니다. " + message, null);
            }

            @Override public void onError(int errorCode, @NonNull String message) {
                showError("네이버 로그인이 취소되었거나 실패했습니다. " + message, null);
            }
        });
    }

    void loginWithKakao() {
        if (BuildConfig.SOCIAL_LOGIN_MOCK) {
            mockLogin("kakao", "카카오 테스트 사용자");
            return;
        }
        if (!requireConfig(activity.getString(R.string.kakao_native_app_key), "KAKAO_NATIVE_APP_KEY")) return;

        Function2<OAuthToken, Throwable, Unit> callback = (token, error) -> {
            if (error != null) showError("카카오 로그인에 실패했습니다.", error);
            else if (token != null) authenticateServer("kakao", "access_token", token.getAccessToken());
            return Unit.INSTANCE;
        };

        if (UserApiClient.getInstance().isKakaoTalkLoginAvailable(activity)) {
            UserApiClient.getInstance().loginWithKakaoTalk(activity, callback);
        } else {
            UserApiClient.getInstance().loginWithKakaoAccount(activity, callback);
        }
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
                        saveSession(response.body(), false);
                    }

                    @Override public void onFailure(Call<Map<String, Object>> call, Throwable error) {
                        showError("서버 연결에 실패했습니다.", error);
                    }
                });
    }

    private void mockLogin(String provider, String displayName) {
        Map<String, String> request = new HashMap<>();
        request.put("provider", provider);
        ApiClient.getClient().create(ApiService.class).mockSocialLogin(request)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(Call<Map<String, Object>> call,
                                                     Response<Map<String, Object>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            showError("개발용 로그인 서버 처리에 실패했습니다. (" + response.code() + ")", null);
                            return;
                        }
                        saveSession(response.body(), true);
                    }

                    @Override public void onFailure(Call<Map<String, Object>> call, Throwable error) {
                        showError("개발용 로그인 서버 연결에 실패했습니다.", error);
                    }
                });
    }

    @SuppressWarnings("unchecked")
    private void saveSession(Map<String, Object> body, boolean mockLogin) {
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
        editor.apply();

        Toast.makeText(activity, "청온에 오신 것을 환영합니다!", Toast.LENGTH_SHORT).show();
        activity.startActivity(new Intent(activity, Main.class));
        activity.finish();
    }

    private boolean requireConfig(String value, String key) {
        if (!value.isEmpty()) return true;
        Toast.makeText(activity, "local.properties에 " + key + " 값을 설정해주세요.", Toast.LENGTH_LONG).show();
        return false;
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private void showError(String message, Throwable error) {
        if (error != null) Log.e(TAG, message, error);
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }
}
