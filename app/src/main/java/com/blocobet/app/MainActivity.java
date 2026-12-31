
package com.blocobet.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setGravity(Gravity.CENTER);
        tela.setPadding(30, 40, 30, 40);
        tela.setBackgroundColor(Color.rgb(16, 24, 39));

        TextView titulo = new TextView(this);
        titulo.setText("🛡️ BLOCO BET");
        titulo.setTextSize(30);
        titulo.setTextColor(Color.rgb(56, 223, 145));
        titulo.setGravity(Gravity.CENTER);

        TextView descricao = new TextView(this);
        descricao.setText("Sua liberdade vale mais que uma aposta.");
        descricao.setTextSize(17);
        descricao.setTextColor(Color.WHITE);
        descricao.setGravity(Gravity.CENTER);

        Button protecao = new Button(this);
        protecao.setText("ATIVAR PROTEÇÃO");
        protecao.setOnClickListener(v ->
            Toast.makeText(this,
                "Estamos preparando sua proteção!",
                Toast.LENGTH_LONG).show()
        );

        tela.addView(titulo);
        tela.addView(descricao);
        tela.addView(protecao);

        setContentView(tela);
    }
}
