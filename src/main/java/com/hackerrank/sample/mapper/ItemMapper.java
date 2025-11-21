package com.hackerrank.sample.mapper;

import com.hackerrank.sample.dto.*;
import com.hackerrank.sample.dto.response.ItemDetailResponseDto;
import com.hackerrank.sample.model.*;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(
        componentModel = "spring",  // Genera @Component automáticamente
        injectionStrategy = InjectionStrategy.CONSTRUCTOR  // Inyección por constructor
)
public interface ItemMapper {
    // ===== Mapeo Entity → DTO =====

    @Mapping(target = "seller", source = "seller", qualifiedByName = "mapSellerInfo")
    @Mapping(target = "category", source = ".", qualifiedByName = "mapCategoryInfo")
    @Mapping(target = "pictures", source = "pictures", qualifiedByName = "mapPictures")
    @Mapping(target = "attributes", source = "attributes", qualifiedByName = "mapAttributes")
    @Mapping(target = "shipping", source = "shipping", qualifiedByName = "mapShippingInfo")
    @Mapping(target = "condition", expression = "java(item.getCondition() != null ? item.getCondition().name() : null)")
    @Mapping(target = "status", expression = "java(item.getStatus() != null ? item.getStatus().name() : null)")
    ItemDetailResponseDto toDetailResponse(Item item);


    ItemDto toItemDto(Item item);

    // ===== Métodos Helper (Named Mappings) =====


    @Named("mapSellerInfo")
    default SellerDto mapSellerInfo(User seller) {
        if (seller == null) return null;

        return SellerDto.builder()
                .username(seller.getUsername())
                .email(seller.getEmail())
                .fullName(seller.getFullName())
                .build();
    }

    @Named("mapCategoryInfo")
    default CategoryDto mapCategoryInfo(Item item) {
        return CategoryDto.builder()
                .id(item.getCategory().getId())
                .name(item.getCategory().getName())
                .path(item.getCategory().getPath())
                .build();
    }

    @Named("mapPictures")
    default List<PictureDto> mapPictures(List<Picture> pictures) {
        if (pictures == null || pictures.isEmpty()) {
            return new ArrayList<>();
        }

        return pictures.stream()
                .map(p -> PictureDto.builder()
                        .url(p.getUrl())
                        .secureUrl(p.getSecureUrl())
                        .build())
                .collect(Collectors.toList());
    }

    @Named("mapAttributes")
    default List<AttributeDto> mapAttributes(List<Attribute> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return new ArrayList<>();
        }

        return attributes.stream()
                .map(a -> AttributeDto.builder()
                        .attributeId(a.getAttributeId())
                        .name(a.getName())
                        .value(a.getValueName())
                        .valueId(a.getValueId())
                        .values(a.getValues())
                        .build())
                .collect(Collectors.toList());
    }

    @Named("mapShippingInfo")
    default ShippingDto mapShippingInfo(Shipping shipping) {
        if (shipping == null) return null;

        return ShippingDto.builder()
                .freeShipping(shipping.getFreeShipping())
                .mode(shipping.getMode())
                .localPickUp(Boolean.parseBoolean(shipping.getLocalPickUp()))
                .estimatedDeliveryDays(shipping.getEstimatedDeliveryDays())
                .build();
    }


    @Named("mapPictureUrls")
    default List<Picture> mapPictureUrls(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return new ArrayList<>();
        }

        return urls.stream()
                .map(url -> new Picture(
                        url,
                        url,
                        500,
                        1200))
                .collect(Collectors.toList());
    }


    @Named("mapShippingRequest")
    default Shipping mapShippingRequest(ShippingDto request) {
        if (request == null) return null;

        return Shipping.builder()
                .freeShipping(request.getFreeShipping())
                .mode(request.getMode())
                .localPickUp(request.getLocalPickUp() != null ?
                        request.getLocalPickUp().toString() : "false")
                .estimatedDeliveryDays(request.getEstimatedDeliveryDays())
                .build();
    }

}
