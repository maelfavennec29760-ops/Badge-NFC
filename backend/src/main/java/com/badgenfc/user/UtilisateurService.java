package com.badgenfc.user;

import com.badgenfc.access.DroitsModifies;
import com.badgenfc.badge.Badge;
import com.badgenfc.badge.BadgeRepository;
import com.badgenfc.door.Porte;
import com.badgenfc.door.PorteRepository;
import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UtilisateurService {
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PorteRepository porteRepository;
    private final PhotoStockage photoStockage;
    private final BadgeRepository badgeRepository;
    private final ApplicationEventPublisher publisher;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, RoleRepository roleRepository, PorteRepository porteRepository, PhotoStockage photoStockage, BadgeRepository badgeRepository, ApplicationEventPublisher publisher) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.porteRepository = porteRepository;
        this.photoStockage = photoStockage;
        this.badgeRepository = badgeRepository;
        this.publisher = publisher;
    }

    // Liste tous les utilisateurs, avec le status de leur badge
    @Transactional(readOnly = true)
    public List<UtilisateurResponse> lister() {
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();
        // Une seule requête pour tous les badges, rangés par id d'utilisateur
        Map<Long, List<Badge>> badgesParUtilisateur = badgeRepository.findAll().stream()
                .collect(Collectors.groupingBy(b -> b.getUtilisateur().getId()));
        return utilisateurs.stream()
                .map(u -> UtilisateurResponse.depuis(u, badgesParUtilisateur.getOrDefault(u.getId(), List.of())))
                .toList();
    }

    // Renvoie un utilisateur par son id, ou une erreur 404
    @Transactional(readOnly = true)
    public UtilisateurResponse trouver(Long id) {
        return repondre(chercher(id));
    }

    // Crée un utilisateur, ou lève une erreur 409 si le matricule est déjà pris
    @Transactional
    public UtilisateurResponse creer(UtilisateurRequest requete) {
        String matricule = requete.matricule().trim();
        if(utilisateurRepository.existsByMatricule(matricule)) {
            throw new ConflitException("Le matricule < " + matricule + " > existe déjà");
        }
        Role role = chercherRole(requete.roleId());
        Utilisateur utilisateur = new Utilisateur(
                matricule,
                requete.nom().trim(),
                requete.prenom().trim(),
                role
        );
        utilisateur.setService(requete.service());
        return repondre(utilisateurRepository.save(utilisateur));
    }

    // Modifie un utilisateur existant
    @Transactional
    public UtilisateurResponse modifier(Long id, UtilisateurRequest requete) {
        Utilisateur utilisateur = chercher(id);
        String matricule = requete.matricule().trim();
        if(utilisateurRepository.existsByMatriculeAndIdNot(matricule, id)) {
            throw new ConflitException("Le matricule < " + matricule + " > existe déjà");
        }
        utilisateur.setMatricule(matricule);
        utilisateur.setNom(requete.nom().trim());
        utilisateur.setPrenom(requete.prenom().trim());
        utilisateur.setService(requete.service());
        utilisateur.setRole(chercherRole(requete.roleId()));
        publisher.publishEvent(new DroitsModifies());
        return repondre(utilisateur);
    }

    // Désactive un utilisateur : on ne le supprime jamais, pour garder l'historique des passages
    @Transactional
    public UtilisateurResponse desactiver(Long id) {
        Utilisateur utilisateur = chercher(id);
        utilisateur.setActif(false);
        publisher.publishEvent(new DroitsModifies());
        return repondre(utilisateur);
    }

    // Accorde une porte en plus de celles du rôle
    @Transactional
    public UtilisateurResponse ajouterPorte(Long id, Long porteId) {
        Utilisateur utilisateur = chercher(id);
        Porte porte = chercherPorte(porteId);
        utilisateur.getPortesEnException().add(porte);
        publisher.publishEvent(new DroitsModifies());
        return repondre(utilisateur);
    }

    // Retire une porte accordée en exception
    @Transactional
    public UtilisateurResponse retirerPorte(Long id, Long porteId) {
        Utilisateur utilisateur = chercher(id);
        Porte porte = chercherPorte(porteId);
        utilisateur.getPortesEnException().remove(porte);
        publisher.publishEvent(new DroitsModifies());
        return repondre(utilisateur);
    }

    // Remplace la photo de l'utilisateur : enregistre la nouvelle, puis supprime l'ancienne
    @Transactional
    public UtilisateurResponse changerPhoto(Long id, MultipartFile fichier) {
        Utilisateur utilisateur = chercher(id);
        String anciennePhoto = utilisateur.getPhotoPath();
        String nouvellePhoto = photoStockage.enregistrer(fichier);
        utilisateur.setPhotoPath(nouvellePhoto);
        photoStockage.supprimer(anciennePhoto);
        return repondre(utilisateur);
    }

    // Renvoie le chemin de la photo d'un utilisateur, ou une 404 s'il n'en a pas
    @Transactional
    public Path cheminPhoto(Long id) {
        Utilisateur utilisateur = chercher(id);
        if(utilisateur.getPhotoPath() == null) {
            throw new RessourceIntrouvableException("L'utilisateur " + id + " n'a pas de photo");
        }
        return photoStockage.chemin(utilisateur.getPhotoPath());
    }

    // Méthode interne : trouve l'utilisateur ou lève une exception 404
    private Utilisateur chercher(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur " + id + " introuvable"));
    }

    // Méthode interne : construit la réponse d'un seul utilisateur, avec ses badges
    private UtilisateurResponse repondre(Utilisateur u) {
        return UtilisateurResponse.depuis(u, badgeRepository.findByUtilisateurId(u.getId()));
    }

    // Méthode interne : trouve le rôle ou lève une exception 404
    private Role chercherRole(Long roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new RessourceIntrouvableException("Rôle " + roleId + " introuvable"));
    }

    // Méthode interne : trouve la porte ou lève une exception 404
    private Porte chercherPorte(Long porteId) {
        return porteRepository.findById(porteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Porte " + porteId + " introuvable"));
    }
}
