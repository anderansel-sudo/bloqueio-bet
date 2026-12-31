package com.blocobet.app;

import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public class BlockList {

    public static Set<String> carregar(Context context) {
        Set<String> sites = new HashSet<>();

        try {
            InputStream arquivo = context.getAssets().open("bloqueados.txt");
            BufferedReader leitor = new BufferedReader(
                new InputStreamReader(arquivo)
            );

            String linha;

            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim().toLowerCase();

                if (!linha.isEmpty()) {
                    sites.add(linha);
                }
            }

            leitor.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sites;
    }
}
