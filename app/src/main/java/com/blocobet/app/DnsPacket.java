package com.blocobet.app;

public class DnsPacket {

    public static String extrairDominio(byte[] dados, int tamanho) {
        if (dados == null || tamanho < 17) {
            return null;
        }

        int posicao = 12;
        StringBuilder dominio = new StringBuilder();

        while (posicao < tamanho) {
            int tamanhoParte = dados[posicao++] & 0xFF;

            if (tamanhoParte == 0) {
                return dominio.length() == 0
                    ? null : dominio.toString();
            }

            if ((tamanhoParte & 0xC0) != 0
                || tamanhoParte > 63
                || posicao + tamanhoParte > tamanho) {
                return null;
            }

            if (dominio.length() > 0) {
                dominio.append(".");
            }

            for (int i = 0; i < tamanhoParte; i++) {
                dominio.append(
                    (char) (dados[posicao++] & 0xFF)
                );
            }
        }

        return null;
    }
}
