package com.example.cheongon.jobtool;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;

/** Payment screen opened after the menu confirmation. Payment processing is not connected yet. */
public class JobtoolPaymentActivity extends AppCompatActivity {
    private Hamburger hamburger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jobtool_payment);
        new TopHeader(this);
        new BottomMenu(this);
        hamburger = new Hamburger(this);
        findViewById(R.id.btnPaymentBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnProPayment).setOnClickListener(view ->
                new AlertDialog.Builder(this)
                        .setTitle("결제 기능 준비 중")
                        .setMessage("토스 테스트 결제는 아직 연결되지 않았어요. 현재는 결제가 진행되지 않습니다.")
                        .setPositiveButton(android.R.string.ok, null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) hamburger.updateLoginState();
    }
}
