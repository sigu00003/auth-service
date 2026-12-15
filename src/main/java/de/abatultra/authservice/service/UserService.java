package de.abatultra.authservice.service;

import de.abatultra.authservice.dto.UserInfoDTO;
import de.abatultra.authservice.exception.UserAlreadyExistsException;
import de.abatultra.authservice.model.Role;
import de.abatultra.authservice.model.User;
import de.abatultra.authservice.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String dummyHash;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserById(UUID id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserByUsername(String username) {
        return userRepository.findUserByUsernameIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findUserByEmailIgnoreCase(email);
    }

    @Transactional
    public UserInfoDTO createUser(String username, String email, String password) {

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new UserAlreadyExistsException("Username already exists: " + username);
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("Email already exists: " + email);
        }

        // Create a new user, encode the password, and save it to the repository.
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.USER); // Default role for new users

        try {
            return UserInfoDTO.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {  // gleichzeitige Registrierung
            throw new UserAlreadyExistsException("Username or email is already in use");
        }

    }

    public boolean matchesPassword(User user, String rawPassword) {
        String hash = (user == null) ? dummyHash : user.getPasswordHash();
        boolean matches = passwordEncoder.matches(rawPassword == null ? "" : rawPassword, hash);
        return user != null && matches;
    }


}
