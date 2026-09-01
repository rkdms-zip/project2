package com.example.cheongon.server;

import android.app.Application;

import com.example.cheongon.R;
import com.kakao.sdk.common.KakaoSdk;
import com.navercorp.nid.NaverIdLoginSDK;

public class CheongonApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        String kakaoKey = getString(R.string.kakao_native_app_key);
        if (!kakaoKey.isEmpty()) {
            KakaoSdk.init(this, kakaoKey);
        }

        String naverId = getString(R.string.naver_client_id);
        String naverSecret = getString(R.string.naver_client_secret);
        if (!naverId.isEmpty() && !naverSecret.isEmpty()) {
            NaverIdLoginSDK.INSTANCE.initialize(
                    this, naverId, naverSecret, getString(R.string.naver_client_name));
        }
    }
}
