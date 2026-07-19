package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.address.AddressCreateRequest;
import com.example.kopling_be.dto.address.AddressResponse;
import com.example.kopling_be.dto.address.AddressUpdateRequest;
import com.example.kopling_be.entity.Address;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.AddressRepository;
import com.example.kopling_be.repository.UserRepository;
import com.example.kopling_be.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    public AddressResponse create(AddressCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User tidak ditemukan: " + request.userId()));

        boolean isDefault = Boolean.TRUE.equals(request.isDefault());

        Address address = Address.builder()
                .user(user)
                .label(request.label())
                .addressText(request.addressText())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .isDefault(isDefault)
                .build();

        Address saved = addressRepository.save(address);

        if (isDefault) {
            clearOtherDefaults(request.userId(), saved.getId());
        }

        return AddressResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getById(UUID id) {
        return AddressResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AddressResponse> getAll(Pageable pageable) {
        return addressRepository.findAll(pageable).map(AddressResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AddressResponse> getByUser(UUID userId, Pageable pageable) {
        return addressRepository.findByUserId(userId, pageable).map(AddressResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getByUser(UUID userId) {
        return addressRepository.findByUserId(userId).stream()
                .map(AddressResponse::from)
                .toList();
    }

    @Override
    public AddressResponse update(UUID id, AddressUpdateRequest request) {
        Address address = findEntity(id);

        if (request.label() != null) address.setLabel(request.label());
        if (request.addressText() != null) address.setAddressText(request.addressText());
        if (request.latitude() != null) address.setLatitude(request.latitude());
        if (request.longitude() != null) address.setLongitude(request.longitude());
        if (request.isDefault() != null) address.setIsDefault(request.isDefault());

        Address saved = addressRepository.save(address);

        if (Boolean.TRUE.equals(saved.getIsDefault())) {
            clearOtherDefaults(saved.getUser().getId(), saved.getId());
        }

        return AddressResponse.from(saved);
    }

    @Override
    public void delete(UUID id) {
        if (!addressRepository.existsById(id)) {
            throw new ResourceNotFoundException("Address tidak ditemukan: " + id);
        }
        addressRepository.deleteById(id);
    }

    private Address findEntity(UUID id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address tidak ditemukan: " + id));
    }

    /**
     * Cuma boleh ada 1 alamat default per user. Setiap kali ada address yang di-set
     * jadi default, address default lain milik user yang sama diturunkan jadi false.
     */
    private void clearOtherDefaults(UUID userId, UUID exceptAddressId) {
        List<Address> defaults = addressRepository.findByUserIdAndIsDefaultTrue(userId);
        List<Address> toClear = defaults.stream()
                .filter(a -> !a.getId().equals(exceptAddressId))
                .peek(a -> a.setIsDefault(false))
                .toList();
        if (!toClear.isEmpty()) {
            addressRepository.saveAll(toClear);
        }
    }
}
