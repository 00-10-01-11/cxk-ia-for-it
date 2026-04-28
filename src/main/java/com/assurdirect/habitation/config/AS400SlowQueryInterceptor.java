package com.assurdirect.habitation.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Intercepteur HTTP qui logue toutes les requêtes dépassant un seuil de durée.
 *
 * Objectif Serious Game – Atelier 3 (Développeur) :
 *   Les stagiaires doivent générer un intercepteur Spring Boot pour logger
 *   les transactions lentes vers l'AS400. Cet intercepteur est la SOLUTION
 *   de référence que le formateur peut révéler en fin d'atelier.
 *
 * Il logue également toutes les requêtes avec leur durée pour alimenter
 * les logs analysés lors de l'Atelier 2 (DevOps / Sécu).
 */
@Component
public class AS400SlowQueryInterceptor implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AS400SlowQueryInterceptor.class);
    private static final long SEUIL_ALERTE_MS = 2_000L;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        long debut = System.currentTimeMillis();

        try {
            chain.doFilter(request, response);
        } finally {
            long duree = System.currentTimeMillis() - debut;
            int status = httpResponse.getStatus();

            if (duree > SEUIL_ALERTE_MS) {
                log.error("[INTERCEPTEUR] 🔴 SLOW REQUEST | {} {} | status={} | durée={}ms > seuil={}ms",
                        method, uri, status, duree, SEUIL_ALERTE_MS);
            } else if (duree > 1_000L) {
                log.warn("[INTERCEPTEUR] 🟡 REQUEST LENTE  | {} {} | status={} | durée={}ms",
                        method, uri, status, duree);
            } else {
                log.info("[INTERCEPTEUR] ✅ REQUEST OK     | {} {} | status={} | durée={}ms",
                        method, uri, status, duree);
            }
        }
    }
}
