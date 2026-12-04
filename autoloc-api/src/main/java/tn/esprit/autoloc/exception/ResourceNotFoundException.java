package tn.esprit.autoloc.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private static final String id ="1" ;

    public ResourceNotFoundException(String entite) {
        super(entite + " introuvable avec l'identifiant " + id);
    }
}
