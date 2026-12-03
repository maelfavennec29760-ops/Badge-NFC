package com.badgenfc.badge;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SignatureBadgeTest {
    // Clé de test
    private final SignatureBadge signature = new SignatureBadge("Lmv5zudMI5iGJU4HI3kUPyGWDd8XnRuUY6jIkQsjlTI=");

    @Test
    void un_badge_signe_est_accepte() {
        String contenu = signature.signer("BADGE-0042");
        assertThat(signature.verifier(contenu)).contains("BADGE-0042");
    }

    @Test
    void un_identifiant_modifie_est_refuse() {
        String contenu = signature.signer("BADGE-0042");
        String falsifie = contenu.replace("BADGE-0042", "BADGE-0043");
        assertThat(signature.verifier(falsifie)).isEmpty();
    }

    @Test
    void une_signature_d_une_autre_cle_est_refusee() {
        SignatureBadge autreCle = new SignatureBadge("Lmv5zudMI5i0OPjUY3kUPyGWDd8XnRuUY6jIkQsjlTI=");
        String contenu = autreCle.signer("BADGE-0042");

        assertThat(signature.verifier(contenu)).isEmpty();
    }

    @Test
    void un_contenu_sans_point_est_refuse() {
        assertThat(signature.verifier("BADGE-0042")).isEmpty();
    }

    @Test
    void un_contenu_null_est_refuse() {
        assertThat(signature.verifier(null)).isEmpty();
    }
}
