
package com.blocobet.app;

import java.util.Arrays;

public class DnsPacketProcessor {

    public static class Pacote {
        public byte[] dns;
        public int tamanho;
        public int portaOrigem;
        public int ipOrigem;
        public int ipDestino;

        public Pacote(byte[] dns, int tamanho,
                      int portaOrigem, int ipOrigem,
                      int ipDestino) {
            this.dns = dns;
            this.tamanho = tamanho;
            this.portaOrigem = portaOrigem;
            this.ipOrigem = ipOrigem;
            this.ipDestino = ipDestino;
        }
    }

    public static Pacote extrair(byte[] dados, int tamanho) {

        if (dados == null || tamanho < 28
                || tamanho > dados.length) {
            return null;
        }

        int versao = (dados[0] >> 4) & 0x0F;
        int tamanhoIp = (dados[0] & 0x0F) * 4;

        if (versao != 4 || tamanhoIp < 20
                || tamanho < tamanhoIp + 8) {
            return null;
        }

        int tamanhoTotal = ((dados[2] & 0xFF) << 8)
                | (dados[3] & 0xFF);

        if (tamanhoTotal < tamanhoIp + 8
                || tamanhoTotal > tamanho) {
            return null;
        }

        if ((dados[9] & 0xFF) != 17) {
            return null;
        }

        int fragmento = ((dados[6] & 0xFF) << 8)
                | (dados[7] & 0xFF);

        if ((fragmento & 0x3FFF) != 0) {
            return null;
        }

        int posicaoUdp = tamanhoIp;

        int portaOrigem = ((dados[posicaoUdp] & 0xFF) << 8)
                | (dados[posicaoUdp + 1] & 0xFF);

        int portaDestino = ((dados[posicaoUdp + 2] & 0xFF) << 8)
                | (dados[posicaoUdp + 3] & 0xFF);

        int tamanhoUdp = ((dados[posicaoUdp + 4] & 0xFF) << 8)
                | (dados[posicaoUdp + 5] & 0xFF);

        if (portaDestino != 53
                || tamanhoUdp < 20
                || tamanhoIp + tamanhoUdp != tamanhoTotal
                || posicaoUdp + tamanhoUdp > tamanho) {
            return null;
        }

        int ipOrigem = ((dados[12] & 0xFF) << 24)
                | ((dados[13] & 0xFF) << 16)
                | ((dados[14] & 0xFF) << 8)
                | (dados[15] & 0xFF);

        int ipDestino = ((dados[16] & 0xFF) << 24)
                | ((dados[17] & 0xFF) << 16)
                | ((dados[18] & 0xFF) << 8)
                | (dados[19] & 0xFF);

        int inicioDns = posicaoUdp + 8;
        int tamanhoDns = tamanhoUdp - 8;

        if (tamanhoDns < 12
                || inicioDns + tamanhoDns > tamanhoTotal) {
            return null;
        }

        byte[] dns = Arrays.copyOfRange(
                dados, inicioDns, inicioDns + tamanhoDns);

        int flags = ((dns[2] & 0xFF) << 8)
                | (dns[3] & 0xFF);

        if ((flags & 0x8000) != 0) {
            return null;
        }

        return new Pacote(
                dns,
                tamanhoDns,
                portaOrigem,
                ipOrigem,
                ipDestino
        );
    }
}
