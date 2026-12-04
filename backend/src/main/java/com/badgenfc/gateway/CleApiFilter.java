package com.badgenfc.gateway;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class CleApiFilter extends OncePerRequestFilter {
    public static final String ENTETE = "X-API-Key";

    private final PasserelleService passerelleService;

    public CleApiFilter(PasserelleService passerelleService) {
        this.passerelleService = passerelleService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain chaine) throws ServletException, IOException {
        String cle = requete.getHeader(ENTETE);
        if(cle != null && !cle.isBlank()) {
            passerelleService.trouverParCle(cle).ifPresent(passerelle -> {
                    // La passerelle devient "l'utilisateur connecté" de cette requête
                    var authentification = new UsernamePasswordAuthenticationToken(
                            passerelle, null, List.of(new SimpleGrantedAuthority("ROLE_PASSERELLE")));
                SecurityContextHolder.getContext().setAuthentication(authentification);
            });
        }
        chaine.doFilter(requete, reponse);
    }
}
