package com.badgenfc.auth;

import com.badgenfc.error.IdentifiantsInvalidesException;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthController(AdminUserRepository adminUserRepository,
                          PasswordEncoder passwordEncoder,
                          TokenService tokenService) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    // POST /api/auth/login : vérifie les identifiants et renvoie un token
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requete) {
        AdminUser admin = adminUserRepository.findByIdentifiant(requete.identifiant())
                // On garde l'admin seulement si le mot de passe correspond au hash
                .filter(a -> passwordEncoder.matches(requete.motDePasse(), a.getMotDePasseHash()))
                .orElseThrow(IdentifiantsInvalidesException::new);

        return new LoginResponse(tokenService.generer(admin.getIdentifiant()));
    }

    // GET /api/auth/moi : renvoie l'admin connecté (route protégée)
    @GetMapping("/moi")
    public Map<String, String> moi(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("Identifiant", jwt.getSubject());
    }
}
