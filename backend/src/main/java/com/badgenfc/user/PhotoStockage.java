package com.badgenfc.user;

import com.badgenfc.error.FichierInvalideException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
public class PhotoStockage {
    private final Path dossier;

    // Lit app.photos.dossier dans application.yaml et crée le dossier s'il n'existe pas
    public PhotoStockage(@Value("${app.photos.dossier}") String dossier) throws IOException {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
        Files.createDirectories(this.dossier);
    }

    // Vérifie le fichier, l'enregistre sous un nom aléatoire et renvoie ce nom
    public String enregistrer(MultipartFile fichier) {
        if(fichier.isEmpty()) {
            throw new FichierInvalideException("Le fichier est vide");
        }
        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire le fichier", e);
        }
        // Le vrai type, lu dans les premiers octets (lève une 400 si ce n'est ni un JPEG ni un PNG)
        String extension = detecterExtension(contenu);
        String nom = UUID.randomUUID().toString() + extension;
        try {
            Files.write(dossier.resolve(nom), contenu);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'enregistrer la photo", e);
        }
        return nom;
    }

    // Renvoie le chemin complet d'une photo, pour pouvoir la lire
    public Path chemin(String nom) {
        return dossier.resolve(nom);
    }

    // Supprime une ancienne photo (ne fait rien si elle n'existe pas)
    public void supprimer(String nom) {
        if(nom == null) {
            return;
        }
        try {
            Files.deleteIfExists(chemin(nom));
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de supprimer l'ancienne photo", e);
        }
    }

    // Lit la signature du fichier (ses premiers octets) pour connaître son vrai type
    private String detecterExtension(byte[] c) {
        // JPEG : FF D8 FF
        if (c.length >= 3
                && (c[0] & 0xFF) == 0xFF
                && (c[1] & 0xFF) == 0xD8
                && (c[2] & 0xFF) == 0xFF
        ) {
            return ".jpg";
        }
        // PNG : 89 50 4E 47 (0x50 0x4E 0x47 = "PNG" en ASCII)
        if(c.length >= 4
                && (c[0] & 0xFF) == 0x89
                && c[1] == 'P'
                && c[2] == 'N'
                && c[3] == 'G'
        ) {
            return ".png";
        }
        throw new FichierInvalideException("Seules les images JPEG et PNG sont acceptées");
    }
}
