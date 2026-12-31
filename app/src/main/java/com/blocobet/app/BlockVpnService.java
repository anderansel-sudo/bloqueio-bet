
package com.blocobet.app;

import android.net.VpnService;
import android.content.Intent;
import android.os.ParcelFileDescriptor;
import android.os.Build;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.ServiceInfo;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Set;

public class BlockVpnService extends VpnService {

    private ParcelFileDescriptor vpnInterface;
    private Thread trabalhador;

    private static final String CANAL = "bloco_bet_vpn";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        try {
            Builder builder = new Builder();

            builder.setSession("Bloco Bet");
            builder.setMtu(1500);
            builder.addAddress("10.0.0.2", 32);
            builder.addDnsServer("10.0.0.1");
            builder.addRoute("10.0.0.1", 32);

            vpnInterface = builder.establish();

            if (vpnInterface == null) {
                stopSelf();
                return START_NOT_STICKY;
            }

            criarNotificacao();

            Notification notificacao =
                    new Notification.Builder(this, CANAL)
                    .setContentTitle("Bloco Bet")
                    .setContentText("Proteção contra sites de apostas")
                    .setSmallIcon(android.R.drawable.ic_lock_lock)
                    .setOngoing(true)
                    .build();

            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(
                    1,
                    notificacao,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED
                );
            } else {
                startForeground(1, notificacao);
            }

            iniciarLeitura();

        } catch (Exception e) {
            e.printStackTrace();
            stopSelf();
            return START_NOT_STICKY;
        }

        return START_NOT_STICKY;
    }

    private void criarNotificacao() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel canal = new NotificationChannel(
                CANAL,
                "Proteção Bloco Bet",
                NotificationManager.IMPORTANCE_LOW
            );

            NotificationManager gerenciador =
                (NotificationManager)
                getSystemService(Context.NOTIFICATION_SERVICE);

            gerenciador.createNotificationChannel(canal);
        }
    }

    private void iniciarLeitura() {

        trabalhador = new Thread(() -> {

            Set<String> bloqueados = BlockList.carregar(this);

            try {
                FileInputStream entrada =
                    new FileInputStream(
                        vpnInterface.getFileDescriptor()
                    );

                FileOutputStream saida =
                    new FileOutputStream(
                        vpnInterface.getFileDescriptor()
                    );

                byte[] buffer = new byte[32767];

                while (!Thread.currentThread().isInterrupted()) {

                    int tamanho = entrada.read(buffer);

                    if (tamanho <= 0) continue;

                    DnsPacketProcessor.Pacote pacote =
                        DnsPacketProcessor.extrair(buffer, tamanho);

                    if (pacote == null) continue;

                    String dominio =
                        DnsPacket.extrairDominio(
                            pacote.dns,
                            pacote.tamanho
                        );

                    if (dominio == null) continue;

                    byte[] resposta;

                    if (DnsBlocker.deveBloquear(
                            dominio, bloqueados)) {

                        resposta = DnsResponse.bloquear(
                            pacote.dns,
                            pacote.tamanho
                        );

                    } else {

                        resposta = DnsForwarder.consultar(
                            this,
                            pacote.dns,
                            pacote.tamanho
                        );
                    }

                    if (resposta == null) continue;

                    byte[] pacoteResposta =
                        DnsPacketBuilder.montar(
                            pacote,
                            resposta
                        );

                    if (pacoteResposta != null) {
                        saida.write(pacoteResposta);
                    }
                }

            } catch (Exception e) {
                if (!Thread.currentThread().isInterrupted()) {
                    e.printStackTrace();
                }
            }
        });

        trabalhador.start();
    }

    @Override
    public void onDestroy() {

        if (trabalhador != null) {
            trabalhador.interrupt();
        }

        try {
            if (vpnInterface != null) {
                vpnInterface.close();
                vpnInterface = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        stopForeground(true);
        super.onDestroy();
    }
}
