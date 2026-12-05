package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.dto.request.AddressRequestDto;
import com.monkmarket.identity_service.dto.request.UpdateProfileRequestDto;
import com.monkmarket.identity_service.dto.response.AddressResponseDto;
import com.monkmarket.identity_service.dto.response.UserProfileResponseDto;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.entity.user.UserAddress;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.repository.RoleRepository;
import com.monkmarket.identity_service.repository.UserAddressRepository;
import com.monkmarket.identity_service.repository.UserRepository;
import com.monkmarket.identity_service.service.RefreshTokenService;
import com.monkmarket.identity_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository addressRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenService refreshTokenService;


    @Override
    public UserProfileResponseDto getProfile(UUID userId) {
        User user = findUser(userId);
        List<String> roles = roleRepository.findRoleNamesByUserId(userId);
        return toProfileDto(user, roles);
    }

    @Override
    @Transactional
    public UserProfileResponseDto updateProfile(UUID userId, UpdateProfileRequestDto request) {
        User user = findUser(userId);

        if (request.firstName() != null)      user.setFirstName(request.firstName());
        if (request.lastName() != null)       user.setLastName(request.lastName());
        if (request.dateOfBirth() != null)    user.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null)         user.setGender(request.gender());
        List<String> roles = roleRepository.findRoleNamesByUserId(userId);
        return toProfileDto(user, roles);
    }

    @Override
    public List<AddressResponseDto> getAddresses(UUID userId) {
        findUser(userId);
        return addressRepository.findByUser_UserId(userId)
                .stream()
                .map(this::toAddressDto)
                .toList();
    }

    @Override
    @Transactional
    public AddressResponseDto addAddress(UUID userId, AddressRequestDto request) {
        User user = findUser(userId);

        if (request.defaultAddress()) {
            addressRepository.clearDefaultForUser(userId);
        }

        UserAddress address = new UserAddress();
        address.setUser(user);
        mapRequestToAddress(request, address);

        return toAddressDto(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponseDto updateAddress(UUID userId, UUID addressId, AddressRequestDto request) {
        UserAddress address = findAddress(userId, addressId);

        if (request.defaultAddress()) {
            addressRepository.clearDefaultForUser(userId);
        }

        mapRequestToAddress(request, address);
        return toAddressDto(address);
    }

    @Override
    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {
        UserAddress address = findAddress(userId, addressId);
        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public void logoutAll(UUID userId) {
        refreshTokenService.revokeAllForUser(userId);
    }

    @Override
    @Transactional
    public void setDefaultAddress(UUID userId, UUID addressId) {
        findAddress(userId, addressId); // ownership check
        addressRepository.clearDefaultForUser(userId);
        addressRepository.setDefault(addressId);
    }


    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> AppException.badRequest("User not found"));
    }

    private UserAddress findAddress(UUID userId, UUID addressId) {
        return addressRepository.findByAddressIdAndUser_UserId(addressId, userId)
                .orElseThrow(() -> AppException.badRequest("Address not found"));
    }

    private void mapRequestToAddress(AddressRequestDto r, UserAddress a) {
        if (r.addressType() != null)    a.setAddressType(r.addressType());
        if (r.fullName() != null)       a.setFullName(r.fullName());
        if (r.phone() != null)          a.setPhone(r.phone());
        if (r.addressLine1() != null)   a.setAddressLine1(r.addressLine1());
        if (r.addressLine2() != null)   a.setAddressLine2(r.addressLine2());
        if (r.city() != null)           a.setCity(r.city());
        if (r.state() != null)          a.setState(r.state());
        if (r.postalCode() != null)     a.setPostalCode(r.postalCode());
        if (r.country() != null)        a.setCountry(r.country());
        a.setDefaultAddress(r.defaultAddress());
    }

    private UserProfileResponseDto toProfileDto(User u, List<String> roles) {
        return new UserProfileResponseDto(
                u.getUserId(), u.getEmail(), u.isEmailVerified(),
                u.getFirstName(), u.getLastName(),
                u.getPhoneNumber(), u.isPhoneVerified(),
                u.getDateOfBirth(), u.getGender(), u.getProfileImageUrl(),
                u.getStatus(), roles, u.getCreatedAt(), u.getLastLoginAt()
        );
    }

    private AddressResponseDto toAddressDto(UserAddress a) {
        return new AddressResponseDto(
                a.getAddressId(), a.getAddressType(), a.getFullName(),
                a.getPhone(), a.getAddressLine1(), a.getAddressLine2(),
                a.getCity(), a.getState(), a.getPostalCode(),
                a.getCountry(), a.isDefaultAddress()
        );
    }
}