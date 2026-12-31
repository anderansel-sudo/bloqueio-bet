
package com.blocobet.app;

public class DnsResponse {

    public static byte[] bloquear(byte[] consulta, int tamanho) {

        if (consulta == null || tamanho < 17 || tamanho > consulta.length) {
            return null;
        }

        int flags = ((consulta[2] & 0xFF) << 8)
                | (consulta[3] & 0xFF);

        if ((flags & 0x8000) != 0) {
            return null;
        }

        byte[] resposta = new byte[tamanho];

        System.arraycopy(consulta, 0, resposta, 0, tamanho);

        resposta[2] = (byte) 0x81;
        resposta[3] = (byte) 0x83;

        resposta[6] = 0;
        resposta[7] = 0;
        resposta[8] = 0;
        resposta[9] = 0;
        resposta[10] = 0;
        resposta[11] = 0;

        return resposta;
    }
}
