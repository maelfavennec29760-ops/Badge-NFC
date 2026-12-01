package com.badgenfc.auth;

import com.badgenfc.error.IdentifiantsInvalidesException;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requete) {
        AdminUser admin = adminUserRepository.findByIdentifiant(requete.identifiant())
                // On garde l'admin seulement si le mot de passe correspond au hash
                .filter(a -> passwordEncoder.matches(requete.motDePasse(), a.getMotDePasseHash()))
                .orElseThrow(IdentifiantsInvalidesException::new);

        return new LoginResponse(tokenService.generer(admin.getIdentifiant()));
    }
}
