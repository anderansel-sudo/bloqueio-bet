
package com.blocobet.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Color;
import android.view.Gravity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.VpnService;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.security.MessageDigest;
import java.security.SecureRandom;

public class MainActivity extends Activity {

    private TextView status;
    private static final int VPN_REQUEST = 100;
    private static final String PREFS = "bloco_bet_config";
    private static final String SALT = "senha_salt";
    private static final String HASH = "senha_hash";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundResource(R.drawable.fundo_bloco_bet);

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

        desativar.setOnClickListener(v -> pedirSenha());

        layout.addView(titulo);
        layout.addView(frase);
        layout.addView(status);
        layout.addView(ativar);
        layout.addView(desativar);

        setContentView(layout);
    }

    private void pedirSenha() {
        SharedPreferences prefs =
            getSharedPreferences(PREFS, MODE_PRIVATE);

        if (!prefs.contains(HASH)) {
            cadastrarSenha();
            return;
        }

        EditText campo = new EditText(this);
        campo.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );
        campo.setHint("Digite sua senha");

        new AlertDialog.Builder(this)
            .setTitle("Proteção por senha")
            .setMessage("Digite a senha para desativar o Bloco Bet.")
            .setView(campo)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Confirmar", (dialog, which) -> {
                String senha = campo.getText().toString();

                if (verificarSenha(senha)) {
                    stopService(
                        new Intent(this, BlockVpnService.class)
                    );
                    status.setText("PROTEÇÃO DESATIVADA");
                    Toast.makeText(
                        this,
                        "Proteção desativada",
                        Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                        this,
                        "Senha incorreta!",
                        Toast.LENGTH_LONG
                    ).show();
                }
            })
            .show();
    }

    private void cadastrarSenha() {
        EditText primeira = new EditText(this);
        primeira.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );
        primeira.setHint("Crie uma senha de 4 a 8 números");

        EditText segunda = new EditText(this);
        segunda.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );
        segunda.setHint("Repita a senha");

        LinearLayout caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        caixa.setPadding(40, 10, 40, 0);
        caixa.addView(primeira);
        caixa.addView(segunda);

        new AlertDialog.Builder(this)
            .setTitle("Criar senha do Bloco Bet")
            .setMessage("Cadastre uma senha para desativar a proteção.")
            .setView(caixa)
            .setCancelable(false)
            .setPositiveButton("Salvar senha", (dialog, which) -> {
                String senha1 = primeira.getText().toString();
                String senha2 = segunda.getText().toString();

                if (senha1.length() < 4 ||
                    senha1.length() > 8 ||
                    !senha1.matches("[0-9]+")) {
                    Toast.makeText(
                        this,
                        "Use de 4 a 8 números.",
                        Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                if (!senha1.equals(senha2)) {
                    Toast.makeText(
                        this,
                        "As senhas não são iguais.",
                        Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                salvarSenha(senha1);

                Toast.makeText(
                    this,
                    "Senha cadastrada! A proteção continua ativa.",
                    Toast.LENGTH_LONG
                ).show();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void salvarSenha(String senha) {
        try {
            byte[] sal = new byte[16];
            new SecureRandom().nextBytes(sal);

            String salTexto = android.util.Base64.encodeToString(
                sal, android.util.Base64.NO_WRAP
            );

            String hash = calcularHash(salTexto + senha);

            getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putString(SALT, salTexto)
                .putString(HASH, hash)
                .apply();

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Não foi possível salvar a senha.",
                Toast.LENGTH_LONG
            ).show();
        }
    }

    private boolean verificarSenha(String senha) {
        try {
            SharedPreferences prefs =
                getSharedPreferences(PREFS, MODE_PRIVATE);

            String sal = prefs.getString(SALT, "");
            String guardado = prefs.getString(HASH, "");

            String informado = calcularHash(sal + senha);

            return MessageDigest.isEqual(
                guardado.getBytes("UTF-8"),
                informado.getBytes("UTF-8")
            );

        } catch (Exception e) {
            return false;
        }
    }

    private String calcularHash(String texto) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] resultado = digest.digest(texto.getBytes("UTF-8"));

        return android.util.Base64.encodeToString(
            resultado, android.util.Base64.NO_WRAP
        );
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
