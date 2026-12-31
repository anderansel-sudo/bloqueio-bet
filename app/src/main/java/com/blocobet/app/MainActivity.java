
package com.blocobet.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private boolean protecaoAtiva = false;
    private TextView status;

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
        status.setText("PROTEÇÃO DESATIVADA");
        status.setTextColor(Color.YELLOW);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);

        Button botao = new Button(this);
        botao.setText("ATIVAR PROTEÇÃO");

        botao.setOnClickListener(v -> {
            protecaoAtiva = !protecaoAtiva;

            if (protecaoAtiva) {
                status.setText("PROTEÇÃO SOLICITADA");
                botao.setText("DESATIVAR PROTEÇÃO");
                Toast.makeText(this,
                    "Próxima etapa: configurar o bloqueio real.",
                    Toast.LENGTH_LONG).show();
            } else {
                status.setText("PROTEÇÃO DESATIVADA");
                botao.setText("ATIVAR PROTEÇÃO");
            }
        });

        layout.addView(titulo);
        layout.addView(frase);
        layout.addView(status);
        layout.addView(botao);

        setContentView(layout);
    }
}
