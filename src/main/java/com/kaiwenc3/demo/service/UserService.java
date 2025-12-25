package com.kaiwenc3.demo.service;

import com.kaiwenc3.demo.dto.AddressDTO;
import com.kaiwenc3.demo.dto.UserRequest;
import com.kaiwenc3.demo.dto.UserResponse;
import com.kaiwenc3.demo.entity.Address;
import com.kaiwenc3.demo.entity.User;
import com.kaiwenc3.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // find all users
    public List<UserResponse> fetchAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(user -> mapUserToUserResponse(user))
                .collect(Collectors.toList());
    }

    // create a new user
    public void addUser(UserRequest userRequest) {
        User user = new User();
        updateUserFromRequest(user, userRequest);
        userRepository.save(user);
    }


    // find user by id
    public Optional<UserResponse> findUserById(Long id) {
        // stream through the userList to find the user with the matching id
        // filter mean apply a function to each element in the stream and return only those that match the condition
        return userRepository.findById(id).map(user -> mapUserToUserResponse(user));

    }
    public boolean updateUser(Long id, UserRequest newUserRequest) {
        return userRepository.findById(id)
                .map(existingUser -> {
                    updateUserFromRequest(existingUser, newUserRequest);
                    userRepository.save(existingUser);
                    return true;
        }).orElse(false);
    }

    private void updateUserFromRequest(User user, UserRequest userRequest) {
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        // map addressDTO to address
        if (userRequest.getAddress() != null) {
            AddressDTO addressDTO = userRequest.getAddress();
            Address address = new Address();
            address.setStreet(addressDTO.getStreet());
            address.setCity(addressDTO.getCity());
            address.setState(addressDTO.getState());
            address.setZipCode(addressDTO.getZipCode());
            user.setAddress(address);
        }
    }

    // let user mapped to userResponse
    private UserResponse mapUserToUserResponse(User user) {
        UserResponse userResponse = new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());
        userResponse.setPhoneNumber(user.getPhoneNumber());
        userResponse.setRole(user.getRole());
        // map address to addressDTO
        if (user.getAddress() != null) {
            AddressDTO addressDTO = new AddressDTO();
            addressDTO.setStreet(user.getAddress().getStreet());
            addressDTO.setCity(user.getAddress().getCity());
            addressDTO.setState(user.getAddress().getState());
            addressDTO.setZipCode(user.getAddress().getZipCode());
            userResponse.setAddress(addressDTO);
        }
        return userResponse;
    }
}
