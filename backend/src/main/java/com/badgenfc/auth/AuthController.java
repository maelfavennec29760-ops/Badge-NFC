package com.badgenfc.auth;

import com.badgenfc.error.IdentifiantsInvalidesException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Authentification", description = "Connexion de l'administrateur")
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
    @Operation(summary = "Se connecter", description = "Renvoie un token JWT à utiliser dans le bouton Authorize")
    @ApiResponse(responseCode = "200", description = "Connexion réussie")
    @ApiResponse(responseCode = "400", description = "Champs manquant ou invalides")
    @ApiResponse(responseCode = "401", description = "Identifiant ou mot de passe incorrect")
    @SecurityRequirements
    // POST /api/auth/login : vérifie les identifiants et renvoie un token
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requete) {
        AdminUser admin = adminUserRepository.findByIdentifiant(requete.identifiant())
                // On garde l'admin seulement si le mot de passe correspond au hash
                .filter(a -> passwordEncoder.matches(requete.motDePasse(), a.getMotDePasseHash()))
                .orElseThrow(IdentifiantsInvalidesException::new);

        return new LoginResponse(tokenService.generer(admin.getIdentifiant()));
    }

    @Operation(summary = "Administrateur connecté", description = "Renvoie l'identifiant associé au token")
    @ApiResponse(responseCode = "200", description = "Token valide")
    @ApiResponse(responseCode = "401", description = "Token absent, expiré ou invalide")
    // GET /api/auth/moi : renvoie l'admin connecté (route protégée)
    @GetMapping("/moi")
    public MoiResponse moi(@AuthenticationPrincipal Jwt jwt) {
        return new MoiResponse(jwt.getSubject());
    }
}
