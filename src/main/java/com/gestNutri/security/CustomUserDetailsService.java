package com.gestNutri.security;

import com.gestNutri.entities.Utilisateur;
import com.gestNutri.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String emailNormalise = email == null ? "" : email.trim();
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(emailNormalise)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouve"));
        return new User(utilisateur.getEmail(), utilisateur.getMotDePasse(),
                List.of(new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().name())));
    }
}
