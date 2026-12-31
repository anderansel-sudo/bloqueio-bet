package com.blocobet.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.content.Intent;
import android.net.VpnService;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;
    private static final int VPN_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(15, 20, 30));

        TextView titulo = new TextView(this);
        titulo.setText("🛡️ BLOCO BET");
        titulo.setTextSize(30);
        titulo.setTextColor(Color.WHITE);
        titulo.setGravity(Gravity.CENTER);

        TextView frase = new TextView(this);
        frase.setText("Sua liberdade vale mais que uma aposta.");
        frase.setTextColor(Color.WHITE);
        frase.setTextSize(16);
        frase.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("Sites cadastrados: "
    + BlockList.carregar(this).size());
        status.setTextColor(Color.YELLOW);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);

        Button botao = new Button(this);
        botao.setText("AUTORIZAR VPN");

        botao.setOnClickListener(v -> {
            Intent intent = VpnService.prepare(this);

            if (intent != null) {
                startActivityForResult(intent, VPN_REQUEST);
            } else {
                status.setText("VPN JÁ AUTORIZADA");
            }
        });

        layout.addView(titulo);
        layout.addView(frase);
        layout.addView(status);
        layout.addView(botao);

        setContentView(layout);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VPN_REQUEST) {
            if (resultCode == RESULT_OK) {
                status.setText(
                    "VPN AUTORIZADA - BLOQUEIO AINDA NÃO ATIVO"
                );
            } else {
                status.setText("AUTORIZAÇÃO NÃO CONCEDIDA");
            }
        }
    }
}
