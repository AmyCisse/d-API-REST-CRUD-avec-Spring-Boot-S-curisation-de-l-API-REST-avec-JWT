package sn.isepat.gestionetudiants.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isepat.gestionetudiants.dto.LoginRequest;
import sn.isepat.gestionetudiants.entity.Utilisateur;
import sn.isepat.gestionetudiants.repository.UtilisateurRepository;
import sn.isepat.gestionetudiants.security.JwtUtil;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public Utilisateur inscrire(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new IllegalStateException("Cet email existe déjà.");
        }

        utilisateur.setMotDePasse(
                passwordEncoder.encode(utilisateur.getMotDePasse())
        );

        if (utilisateur.getRole() == null || utilisateur.getRole().isBlank()) {
            utilisateur.setRole("USER");
        }

        return utilisateurRepository.save(utilisateur);
    }

    public String authentifier(LoginRequest loginRequest) {
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(loginRequest.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException("Email ou mot de passe incorrect."));

        if (!passwordEncoder.matches(
                loginRequest.getMotDePasse(),
                utilisateur.getMotDePasse())) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect.");
        }

        return jwtUtil.genererToken(utilisateur.getEmail());
    }
}
