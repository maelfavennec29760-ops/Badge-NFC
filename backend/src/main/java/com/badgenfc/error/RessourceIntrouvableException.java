package com.badgenfc.error;

// Levée quand on cherche quelque chose qui n'existe pas -> 404
public class RessourceIntrouvableException extends RuntimeException{
    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
