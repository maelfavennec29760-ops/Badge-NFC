package com.badgenfc.user;

import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoleService {
    private final RoleRepository roleRepository;
    private final GroupeRepository groupeRepository;
    private final UtilisateurRepository utilisateurRepository;

    public RoleService(RoleRepository roleRepository, GroupeRepository groupeRepository, UtilisateurRepository utilisateurRepository) {
        this.roleRepository = roleRepository;
        this.groupeRepository = groupeRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Liste tous les rôles
    @Transactional(readOnly = true)
    public List<RoleResponse> lister() {
        return roleRepository.findAll().stream()
                .map(RoleResponse::depuis)
                .toList();
    }

    // Renvoie un rôle par son id, ou une erreur 404
    @Transactional(readOnly = true)
    public RoleResponse trouver(Long id) {
        return RoleResponse.depuis(chercher(id));
    }

    // Crée un rôle rattaché à un groupe existant
    @Transactional
    public RoleResponse creer(RoleRequest requete) {
        String nom = requete.nom().trim();
        if(roleRepository.existsByNom(nom)) {
            throw new ConflitException("Le rôle < " + nom + " > existe déjà");
        }
        Long groupeId = requete.groupeId();
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Groupe " + groupeId + " introuvable"));
        Role role = new Role(nom, groupe);
        role.setAccesDimanche(requete.accesDimanche());
        return RoleResponse.depuis(roleRepository.save(role));
    }

    // Modifie un rôle existant (nom, accès le dimanche, groupe)
    @Transactional
    public RoleResponse modifier(Long id, RoleRequest requete) {
        Role role = chercher(id);
        String nom = requete.nom().trim();
        if(roleRepository.existsByNomAndIdNot(nom, id)) {
            throw new ConflitException("Le rôle < " + nom + " > existe déjà");
        }
        Long groupeId = requete.groupeId();
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Groupe " + groupeId + " introuvable"));
        role.setNom(nom);
        role.setAccesDimanche(requete.accesDimanche());
        role.setGroupe(groupe);
        return RoleResponse.depuis(role);
    }

    @Transactional
    public void supprimer(Long id) {
        Role role = chercher(id);
        if(utilisateurRepository.existsByRoleId(id)) {
            throw new ConflitException("Impossible de supprimer ce rôle : il est encore attribué à un utilisateur");
        }
        roleRepository.delete(role);
    }

    private Role chercher(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Rôle " + id + " introuvable"));
    }
}
