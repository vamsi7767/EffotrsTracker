package com.service.impl;



import java.util.List;

import org.springframework.stereotype.Service;

import com.entity.User;
import com.exception.DuplicateResourceException;
import com.exception.ResourceNotFoundException;
import com.repository.UserRepository;
import com.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    // Constructor Injection
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User saveUser(User user) {

        if (userRepository.existsByEmployeeId(user.getEmployeeId())) {
            throw new DuplicateResourceException("Employee Id already exists.");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Email already exists.");
        }

        return userRepository.save(user);
    }

    @Override
    public User updateUser(User user) {

        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with Id : " + user.getId()));

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setDepartment(user.getDepartment());
        existingUser.setDesignation(user.getDesignation());
        existingUser.setRole(user.getRole());
        existingUser.setStatus(user.getStatus());

        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with Id : " + id));

        userRepository.delete(user);
    }

    @Override
    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with Id : " + id));
    }

    @Override
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }
    
    @Override
    public User authenticate(String email, String password) {

        return userRepository
                .findByEmailAndPassword(email, password)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid Email or Password"));

    }
}
