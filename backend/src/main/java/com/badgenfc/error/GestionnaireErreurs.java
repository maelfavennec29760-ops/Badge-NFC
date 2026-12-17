package com.badgenfc.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.ErrorResponse;

import java.util.LinkedHashMap;
import java.util.Map;

// Intercepte les exceptions levées par TOUS les contrôleur
@RestControllerAdvice
public class GestionnaireErreurs {
    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    // 404 : ressource introuvable
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail introuvable (RessourceIntrouvableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // 409 : conflit métier (matricule déjà pris, etc...)
    @ExceptionHandler(ConflitException.class)
    public ProblemDetail conflit(ConflitException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // 400 : formulaire invalide (@Valid sur un DTO), avec la liste des champs en erreur
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            erreurs.put(erreur.getField(), erreur.getDefaultMessage());
        }
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Certains champs sont invalides");
        probleme.setProperty("erreurs", erreurs);
        return probleme;
    }

    // 409 : la base refuse (contrainte UNIQUE, index "un seul badge actif", clé étrangère...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrite(DataIntegrityViolationException ex) {
        log.warn("Violation de contrainte en base : {}", ex.getMostSpecificCause().getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "L'opération entre en conflit avec des données existantes");
    }

    // 500 : tout le rest, c'est à dire un bug imprévu
    @ExceptionHandler(Exception.class)
    public ProblemDetail inattendue(Exception ex) {
        if(ex instanceof ErrorResponse errorResponse) {
            return errorResponse.getBody();
        }
        log.error("Erreur inattendue", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
    }

    // 401 : échec de connexion
    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ProblemDetail identifiantsInvalides(IdentifiantsInvalidesException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    // 400 : fichier refusé (mauvais type, fichier vide...)
    @ExceptionHandler(FichierInvalideException.class)
    public ProblemDetail fichierInvalide(FichierInvalideException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // 413 : fichier plus gros que la limite de application.yaml
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail fichierTropGros(MaxUploadSizeExceededException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE, "Le fichier ne doit pas dépasser 2 Mo");
    }

    // 400 : JSON mal formé, ou valeur inconnue (ex : un motif qui n'existe pas dans l'enum)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpsIllisible(HttpMessageNotReadableException ex) {
        log.warn("Corps de requête illisible : {}", ex.getMostSpecificCause().getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Le corps de la requête est invalide");
    }

    // 400 : paramètre d'URL obligatoire absent (ex : /api/badges sans utilisateurId)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public  ProblemDetail parametreManquant(MissingServletRequestParameterException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Le paramètre < " + ex.getParameterName() + " > est obligatoire");
    }

    // 400 : paramètre d'URL du mauvais type (ex : utilisateurId=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametreInvalide(MethodArgumentTypeMismatchException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Le paramètre < " + ex.getName() + " > est invalide");
    }

    // Client parti pendant un fux SSE (onglet fermé, page rechargé) : normal, et plus personne à qui répondre
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void clientDeconnecte(AsyncRequestNotUsableException ex) {
        log.debug("Client déconnecté : {} ", ex.getMessage());
    }
}
