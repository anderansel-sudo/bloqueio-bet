
package com.blocobet.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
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

        layout.setBackgroundResource(
            R.drawable.fundo_bloco_bet
        );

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
        status.setText(
            "Sites cadastrados: " + BlockList.carregar(this).size()
        );
        status.setTextColor(Color.YELLOW);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);

        Button ativar = new Button(this);
        ativar.setText("ATIVAR PROTEÇÃO");

        ativar.setOnClickListener(v -> {
            Intent intent = VpnService.prepare(this);

            if (intent != null) {
                startActivityForResult(intent, VPN_REQUEST);
            } else {
                iniciarVpn();
            }
        });

        Button desativar = new Button(this);
        desativar.setText("DESATIVAR PROTEÇÃO");

        desativar.setOnClickListener(v -> {
            stopService(new Intent(this, BlockVpnService.class));
            status.setText("PROTEÇÃO DESATIVADA");
        });

        layout.addView(titulo);
        layout.addView(frase);
        layout.addView(status);
        layout.addView(ativar);
        layout.addView(desativar);

        setContentView(layout);
    }

    private void iniciarVpn() {
        Intent servico = new Intent(this, BlockVpnService.class);

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(servico);
            } else {
                startService(servico);
            }

            status.setText("INICIANDO PROTEÇÃO...");
        } catch (Exception e) {
            status.setText("ERRO AO INICIAR A PROTEÇÃO");
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VPN_REQUEST) {
            if (resultCode == RESULT_OK) {
                iniciarVpn();
            } else {
                status.setText("AUTORIZAÇÃO NÃO CONCEDIDA");
            }
        }
    }
}
