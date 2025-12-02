package com.kelompok1.pizzadelivery.security;

import com.kelompok1.pizzadelivery.entity.User;
import com.kelompok1.pizzadelivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

  @Autowired
  private UserRepository userRepository;

  @Override
  @Transactional
  public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
    // Coba cari by username dulu, kalau ga ada cari by email
    User user = userRepository.findByUsername(usernameOrEmail)
        .or(() -> userRepository.findByEmail(usernameOrEmail))
        .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan: " + usernameOrEmail));

    // Pakai username kalau ada, fallback ke email
    String identifier = user.getUsername() != null ? user.getUsername() : user.getEmail();

    return org.springframework.security.core.userdetails.User.builder()
        .username(identifier)
        .password(user.getPassword())
        .authorities(getAuthorities(user))
        .accountExpired(false)
        .accountLocked(!user.getActive())
        .credentialsExpired(false)
        .disabled(!user.getActive())
        .build();
  }

  private Collection<? extends GrantedAuthority> getAuthorities(User user) {
    return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
  }
}
