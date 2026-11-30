package com.gestNutri.service.implementation;

import com.gestNutri.dto.resquest.UtilisateurMiseAJourResquest;
import com.gestNutri.dto.resquest.UtilisateurResquest;
import com.gestNutri.dto.response.UtilisateurResponse;
import com.gestNutri.entities.Utilisateur;
import com.gestNutri.exception.ResourceNotFoundException;
import com.gestNutri.repository.UtilisateurRepository;
import com.gestNutri.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class UtilisateurImplementation implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurImplementation(UtilisateurRepository utilisateurRepository,
                                      PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UtilisateurResponse create(UtilisateurResquest request) {
        String email = normaliserEmail(request.email());
        if (utilisateurRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un utilisateur avec cet email existe deja.");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        utilisateur.setRole(request.role());

        return versResponse(utilisateurRepository.save(utilisateur));
    }

    @Override
    @Transactional(readOnly = true)
    public UtilisateurResponse findById(Long id) {
        return versResponse(trouver(id));
    }

    @Override
    @Transactional
    public UtilisateurResponse update(Long id, UtilisateurMiseAJourResquest request) {
        Utilisateur utilisateur = trouver(id);
        String email = normaliserEmail(request.email());
        utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Un utilisateur avec cet email existe deja.");
                });

        utilisateur.setEmail(email);
        utilisateur.setRole(request.role());
        if (request.motDePasse() != null && !request.motDePasse().isBlank()) {
            utilisateur.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        }

        return versResponse(utilisateurRepository.save(utilisateur));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Utilisateur utilisateur = trouver(id);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && utilisateur.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer le compte actuellement connecte.");
        }
        utilisateurRepository.delete(utilisateur);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UtilisateurResponse> findAll() {
        return utilisateurRepository.findAll().stream()
                .map(this::versResponse)
                .toList();
    }

    private Utilisateur trouver(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve."));
    }

    private UtilisateurResponse versResponse(Utilisateur utilisateur) {
        return new UtilisateurResponse(utilisateur.getId(), utilisateur.getEmail(), utilisateur.getRole());
    }

    private String normaliserEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
