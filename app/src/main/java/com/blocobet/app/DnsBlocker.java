package com.blocobet.app;

import java.util.Set;
import java.util.Locale;

public class DnsBlocker {

    public static boolean deveBloquear(
        String dominio, Set<String> bloqueados) {

        if (dominio == null || bloqueados == null) {
            return false;
        }

        dominio = dominio
            .trim()
            .toLowerCase(Locale.ROOT);

        while (dominio.endsWith(".")) {
            dominio = dominio.substring(0, dominio.length() - 1);
        }

        for (String site : bloqueados) {
            if (dominio.equals(site)
                || dominio.endsWith("." + site)) {
                return true;
            }
        }

        return false;
    }
}
