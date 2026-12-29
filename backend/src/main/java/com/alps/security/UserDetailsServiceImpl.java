package com.alps.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) {
        // TODO: Implement user loading from database
        // For now, throw exception to indicate not yet connected to DB
        throw new RuntimeException("User details service not yet implemented - no database connection");
    }
}