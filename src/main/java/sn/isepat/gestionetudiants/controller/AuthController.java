package sn.isepat.gestionetudiants.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isepat.gestionetudiants.dto.ApiError;
import sn.isepat.gestionetudiants.dto.LoginRequest;
import sn.isepat.gestionetudiants.dto.TokenResponse;
import sn.isepat.gestionetudiants.entity.Utilisateur;
import sn.isepat.gestionetudiants.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription et authentification JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Inscrire un utilisateur")
    public ResponseEntity<Object> register(@RequestBody Utilisateur utilisateur) {
        if (utilisateur.getNom() == null || utilisateur.getNom().isBlank()
                || utilisateur.getEmail() == null || utilisateur.getEmail().isBlank()
                || utilisateur.getMotDePasse() == null || utilisateur.getMotDePasse().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ApiError(400, "Nom, email et mot de passe sont obligatoires."));
        }

        try {
            Utilisateur inscrit = authService.inscrire(utilisateur);
            inscrit.setMotDePasse(null);
            return ResponseEntity.status(HttpStatus.CREATED).body(inscrit);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiError(409, e.getMessage()));
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Authentifier un utilisateur et récupérer un Token JWT")
    public ResponseEntity<Object> login(@RequestBody LoginRequest loginRequest) {
        try {
            String token = authService.authentifier(loginRequest);
            return ResponseEntity.ok(new TokenResponse(token));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiError(401, e.getMessage()));
        }
    }
}
