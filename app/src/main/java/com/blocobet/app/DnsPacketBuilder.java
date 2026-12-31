
package com.blocobet.app;

public class DnsPacketBuilder {

    public static byte[] montar(
            DnsPacketProcessor.Pacote original,
            byte[] respostaDns) {

        if (original == null || respostaDns == null
                || respostaDns.length < 12
                || respostaDns.length > 65507) {
            return null;
        }

        int tamanhoUdp = 8 + respostaDns.length;
        int tamanhoIp = 20 + tamanhoUdp;

        if (tamanhoIp > 65535) return null;

        byte[] pacote = new byte[tamanhoIp];

        pacote[0] = 0x45;
        escrever16(pacote, 2, tamanhoIp);
        escrever16(pacote, 6, 0x4000);

        pacote[8] = 64;
        pacote[9] = 17;

        escrever32(pacote, 12, original.ipDestino);
        escrever32(pacote, 16, original.ipOrigem);

        escrever16(pacote, 10, checksum(pacote, 0, 20));

        escrever16(pacote, 20, 53);
        escrever16(pacote, 22, original.portaOrigem);
        escrever16(pacote, 24, tamanhoUdp);

        System.arraycopy(
                respostaDns, 0,
                pacote, 28,
                respostaDns.length
        );

        int checksumUdp = checksumUdp(pacote, tamanhoUdp);

        escrever16(pacote, 26,
                checksumUdp == 0 ? 0xFFFF : checksumUdp);

        return pacote;
    }

    private static int checksumUdp(byte[] pacote, int tamanho) {

        long soma = 0;

        for (int i = 12; i < 20; i += 2) {
            soma += ((pacote[i] & 0xFF) << 8)
                    | (pacote[i + 1] & 0xFF);
        }

        soma += 17;
        soma += tamanho;

        for (int i = 20; i < 20 + tamanho; i += 2) {
            int valor = (pacote[i] & 0xFF) << 8;

            if (i + 1 < 20 + tamanho) {
                valor |= pacote[i + 1] & 0xFF;
            }

            soma += valor;
        }

        while ((soma >> 16) != 0) {
            soma = (soma & 0xFFFF) + (soma >> 16);
        }

        return (int) (~soma) & 0xFFFF;
    }

    private static void escrever16(
            byte[] dados, int posicao, int valor) {
        dados[posicao] = (byte) (valor >> 8);
        dados[posicao + 1] = (byte) valor;
    }

    private static void escrever32(
            byte[] dados, int posicao, int valor) {
        dados[posicao] = (byte) (valor >> 24);
        dados[posicao + 1] = (byte) (valor >> 16);
        dados[posicao + 2] = (byte) (valor >> 8);
        dados[posicao + 3] = (byte) valor;
    }

    private static int checksum(
            byte[] dados, int inicio, int tamanho) {

        long soma = 0;

        for (int i = inicio; i < inicio + tamanho; i += 2) {
            int valor = (dados[i] & 0xFF) << 8;

            if (i + 1 < inicio + tamanho) {
                valor |= dados[i + 1] & 0xFF;
            }

            soma += valor;
        }

        while ((soma >> 16) != 0) {
            soma = (soma & 0xFFFF) + (soma >> 16);
        }

        return (int) (~soma) & 0xFFFF;
    }
}
