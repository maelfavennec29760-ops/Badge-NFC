package com.badgenfc.user;

import com.badgenfc.error.ConflitException;
import com.badgenfc.error.RessourceIntrouvableException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GroupeService {
    private final GroupeRepository groupeRepository;
    private final RoleRepository roleRepository;

    public GroupeService(GroupeRepository groupeRepository, RoleRepository roleRepository) {
        this.groupeRepository = groupeRepository;
        this.roleRepository = roleRepository;
    }

    // Liste de tous les groupes
    @Transactional(readOnly = true)
    public List<GroupeResponse> lister() {
        return groupeRepository.findAll().stream()
                .map(GroupeResponse::depuis)
                .toList();
    }

    // Renvoie un groupe par son id, ou une erreur 404
    @Transactional(readOnly = true)
    public GroupeResponse trouver(Long id) {
        return GroupeResponse.depuis(chercher(id));
    }

    // Crée un groupe, ou lève une erreur 409 si le nom est déjà pris
    @Transactional
    public GroupeResponse creer(GroupeRequest requete) {
        String nom = requete.nom().trim();
        if (groupeRepository.existsByNom(nom)) {
            throw new ConflitException("Le groupe < " + nom + " > existe déjà");
        }
        Groupe groupe = groupeRepository.save(new Groupe(nom));
        return GroupeResponse.depuis(groupe);
    }

    // Renomme un groupe existant
    @Transactional
    public GroupeResponse modifier(Long id, GroupeRequest requete) {
        Groupe groupe = chercher(id);
        String nom = requete.nom().trim();
        if(groupeRepository.existsByNomAndIdNot(nom, id)) {
            throw new ConflitException("Le groupe < " + nom + " > existe déjà");
        }
        groupe.setNom(nom);
        return GroupeResponse.depuis(groupe);
    }

    // Supprime un groupe, seulement s'il ne contient plus aucun rôle
    @Transactional
    public void supprimer(Long id) {
        Groupe groupe = chercher(id);
        if(roleRepository.existsByGroupeId(id)) {
            throw new ConflitException("Impossible de supprimer ce groupe : il contient encore des rôles");
        }
        groupeRepository.delete(groupe);
    }

    // Méthode interne : trouve l'entité ou lève une exception
    private Groupe chercher(Long id) {
        return groupeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Groupe" + id + "introuvable"));
    }
}
