package com.example.kopling_be.service;

import com.example.kopling_be.dto.address.AddressCreateRequest;
import com.example.kopling_be.dto.address.AddressResponse;
import com.example.kopling_be.dto.address.AddressUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface AddressService {
    AddressResponse create(AddressCreateRequest request);
    AddressResponse getById(UUID id);
    Page<AddressResponse> getAll(Pageable pageable);
    Page<AddressResponse> getByUser(UUID userId, Pageable pageable);
    List<AddressResponse> getByUser(UUID userId);
    AddressResponse update(UUID id, AddressUpdateRequest request);
    void delete(UUID id);
}
