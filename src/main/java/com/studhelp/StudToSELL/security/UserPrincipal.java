package com.studhelp.StudToSELL.security;

import com.studhelp.StudToSELL.entity.Utilisateur;
import com.studhelp.StudToSELL.entity.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class UserPrincipal implements UserDetails {

    private Long id;
    private String nom;
    private String email;
    private String motDePasse;
    private Role role;
    private Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, String nom, String email, String motDePasse, Role role,
                         Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.authorities = authorities;
    }

    public static UserPrincipal create(Utilisateur utilisateur) {
        Collection<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().name())
        );

        return new UserPrincipal(
                utilisateur.getId(),
                utilisateur.getNom(),
                utilisateur.getEmail(),
                utilisateur.getMotDePasse(),
                utilisateur.getRole(),
                authorities
        );
    }

    // Getters
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public Role getRole() { return role; }

    // Implémentation UserDetails
    @Override
    public String getUsername() { return email; }

    @Override
    public String getPassword() { return motDePasse; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}