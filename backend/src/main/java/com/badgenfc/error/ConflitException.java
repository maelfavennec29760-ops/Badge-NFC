package com.badgenfc.error;

// Levée quand une action entre en conflit avec l'existant -> 409
// Matricule déjà assigné etc ...
public class ConflitException extends RuntimeException{
    public ConflitException(String message) {
        super(message);
    }
}
