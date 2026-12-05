package com.monkmarket.identity_service.dto.response;


import java.util.List;

public record SellerApplicationDetailsResponseDto(
    SellerBasicInformationResponseDto seller,
    SellerBusinessDetailsResponseDto business,
    List<SellerDocumentResponseDto> documents,
    List<SellerPickupAddressResponseDto> pickupAddress,
    SellerBankAccountResponseDto bankAccount,
    SellerApplicationMetadataResponseDto application
) {
}
