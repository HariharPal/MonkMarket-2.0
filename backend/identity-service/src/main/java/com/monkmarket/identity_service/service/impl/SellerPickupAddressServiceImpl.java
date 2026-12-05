
package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.dto.request.SellerPickupAddressRequestDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.mapper.SellerPickupAddressMapper;
import com.monkmarket.identity_service.repository.SellerPickupAddressRepository;
import com.monkmarket.identity_service.repository.SellerProfileRepository;
import com.monkmarket.identity_service.service.SellerPickupAddressService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SellerPickupAddressServiceImpl implements SellerPickupAddressService {

    private final SellerPickupAddressRepository sellerPickupAddressRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final SellerPickupAddressMapper sellerPickupAddressMapper;


    @Override
    @Transactional(readOnly = true)
    public List<SellerPickupAddressResponseDto> getPickupAddresses(UUID sellerId) {
        if (!sellerProfileRepository.existsById(sellerId)) {
            throw AppException.notFound("Seller", sellerId);
        }

        List<SellerPickupAddress> pickupAddresses = sellerPickupAddressRepository.findAllBySellerIdOrderByCreatedAtAsc(sellerId);

        return pickupAddresses.stream().map(sellerPickupAddressMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SellerPickupAddressResponseDto getPickupAddress(UUID sellerId, UUID addressId) {
        if (!sellerProfileRepository.existsById(sellerId)) {
            throw AppException.notFound("Seller", sellerId);
        }

        SellerPickupAddress pickupAddress = sellerPickupAddressRepository.findByAddressIdAndSellerId(addressId, sellerId).orElseThrow(()-> AppException.notFound("No such address exists", addressId));

        return sellerPickupAddressMapper.toDto(pickupAddress);

    }

    private void clearDefault(UUID sellerId) {
        sellerPickupAddressRepository
                .findFirstBySellerIdAndIsDefaultTrue(sellerId)
                .ifPresent(address -> {
                    address.setDefault(false);
                    sellerPickupAddressRepository.saveAndFlush(address);
                });
    }

    @Override
    @Transactional
    public SellerPickupAddressResponseDto createPickupAddress(SellerPickupAddressRequestDto request, UUID sellerId) {
        if (!sellerProfileRepository.existsById(sellerId)) {
            throw AppException.notFound("Seller", sellerId);
        }


        boolean defaulty = request.isDefault() || !sellerPickupAddressRepository.existsBySellerIdAndIsDefaultTrue(sellerId);
        if(defaulty){
            clearDefault(sellerId);
        }

        SellerPickupAddress address = sellerPickupAddressMapper.requestToEntity(new SellerPickupAddress(), request);

        address.setSellerId(sellerId);
        address.setDefault(defaulty);


        SellerPickupAddress saved = sellerPickupAddressRepository.save(address);

        return sellerPickupAddressMapper.toDto(saved);
    }

    @Override
    @Transactional
    public SellerPickupAddressResponseDto updatePickupAddress(UUID addressId, SellerPickupAddressRequestDto request, UUID sellerId) {
        if (!sellerProfileRepository.existsById(sellerId)) {
            throw AppException.notFound("Seller", sellerId);
        }

        SellerPickupAddress address = sellerPickupAddressRepository.findByAddressIdAndSellerId(addressId, sellerId).orElseThrow(()-> AppException.notFound("Pickup address", addressId));

        boolean defaulty = request.isDefault() || !sellerPickupAddressRepository.existsBySellerIdAndIsDefaultTrue(sellerId) || address.isDefault();

        if(defaulty){
            clearDefault(sellerId);
        }


        sellerPickupAddressMapper.requestToEntity(address, request);
        address.setDefault(defaulty);

        sellerPickupAddressRepository.save(address);

        return sellerPickupAddressMapper.toDto(address);
    }

    @Override
    @Transactional
    public void deletePickupAddress(UUID addressId, UUID sellerId) {
        if (!sellerProfileRepository.existsById(sellerId)) {
            throw AppException.notFound("Seller", sellerId);
        }

        SellerPickupAddress address = sellerPickupAddressRepository.findByAddressIdAndSellerId(addressId, sellerId).orElseThrow(()-> AppException.notFound("Pickup address", addressId));

        boolean isdefault = address.isDefault();

        sellerPickupAddressRepository.delete(address);
        sellerPickupAddressRepository.flush();


        if (!sellerPickupAddressRepository.existsBySellerIdAndIsDefaultTrue(sellerId)) {
            List<SellerPickupAddress> remaining = sellerPickupAddressRepository.findAllBySellerIdOrderByCreatedAtAsc(sellerId);
            if (!remaining.isEmpty()) {
                SellerPickupAddress nextDefault = remaining.get(0);
                nextDefault.setDefault(true);
                sellerPickupAddressRepository.save(nextDefault);
            }
        }
    }
}
