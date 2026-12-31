
package com.blocobet.app;

import android.net.VpnService;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class DnsForwarder {

    public static byte[] consultar(
            VpnService vpn,
            byte[] consulta,
            int tamanho) {

        if (vpn == null || consulta == null
                || tamanho < 17 || tamanho > consulta.length) {
            return null;
        }

        try (DatagramSocket socket = new DatagramSocket()) {

            if (!vpn.protect(socket)) {
                return null;
            }

            socket.setSoTimeout(4000);

            InetAddress servidor =
                    InetAddress.getByName("1.1.1.1");

            DatagramPacket envio = new DatagramPacket(
                    consulta, tamanho, servidor, 53);

            socket.send(envio);

            byte[] buffer = new byte[4096];

            DatagramPacket recebimento = new DatagramPacket(
                    buffer, buffer.length);

            socket.receive(recebimento);

            if (!recebimento.getAddress().equals(servidor)
                    || recebimento.getPort() != 53
                    || recebimento.getLength() < 12) {
                return null;
            }

            byte[] resposta =
                    new byte[recebimento.getLength()];

            System.arraycopy(
                    recebimento.getData(),
                    recebimento.getOffset(),
                    resposta,
                    0,
                    recebimento.getLength());

            return resposta;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
