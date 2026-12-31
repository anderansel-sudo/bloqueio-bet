
package com.blocobet.app;

import java.util.Locale;

public class DnsPacket {

    public static String extrairDominio(byte[] dados, int tamanho) {

        if (dados == null || tamanho < 17 || tamanho > dados.length) {
            return null;
        }

        int flags = ((dados[2] & 0xFF) << 8)
                | (dados[3] & 0xFF);

        if ((flags & 0x8000) != 0) {
            return null;
        }

        int perguntas = ((dados[4] & 0xFF) << 8)
                | (dados[5] & 0xFF);

        if (perguntas != 1) {
            return null;
        }

        int posicao = 12;
        StringBuilder dominio = new StringBuilder();

        while (posicao < tamanho) {

            int tamanhoParte = dados[posicao++] & 0xFF;

            if (tamanhoParte == 0) {

                if (dominio.length() == 0 || posicao + 4 > tamanho) {
                    return null;
                }

                int tipo = ((dados[posicao] & 0xFF) << 8)
                        | (dados[posicao + 1] & 0xFF);

                int classe = ((dados[posicao + 2] & 0xFF) << 8)
                        | (dados[posicao + 3] & 0xFF);

                if (classe != 1 || tipo < 1 || tipo > 255) {
                    return null;
                }

                return dominio.toString().toLowerCase(Locale.ROOT);
            }

            if (tamanhoParte > 63
                    || (tamanhoParte & 0xC0) != 0
                    || posicao + tamanhoParte > tamanho) {
                return null;
            }

            if (dominio.length() > 0) {
                dominio.append(".");
            }

            if (dominio.length() + tamanhoParte > 253) {
                return null;
            }

            for (int i = 0; i < tamanhoParte; i++) {
                int caractere = dados[posicao++] & 0xFF;

                if (caractere < 33 || caractere > 126) {
                    return null;
                }

                dominio.append((char) caractere);
            }
        }

        return null;
    }
}
