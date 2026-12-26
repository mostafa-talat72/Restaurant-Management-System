package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ContactInfoDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ContactInfoRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.ContactInfoMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.ContactInfo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ContactInfoRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ContactInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

// Rules: email is unique (checked through ContactInfoRepo before insert), and
// every missing id goes through findContactInfoOrThrow (404).
@Service
@RequiredArgsConstructor
public class ContactInfoServiceImpl implements ContactInfoService {

    private final ContactInfoRepo contactInfoRepo;
    private final ContactInfoMapper contactInfoMapper;
    private final MessageResolver messageResolver;

    @Cacheable(value = "contactInfos", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public List<ContactInfoDTO> getAllContactInfos() {
        List<ContactInfo> contactInfos = contactInfoRepo.findAll();

        return contactInfoMapper.convertFromContactInfoListToContactInfoDtoList(contactInfos);
    }

    @Cacheable(value = "contactInfos", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public ContactInfoDTO getContactInfoById(Long id) {
        return contactInfoMapper.convertFromContactInfoToContactInfoDto(
                findContactInfoOrThrow(id)
        );
    }

    @CacheEvict(value = "contactInfos", allEntries = true)
    @Transactional
    @Override
    public ContactInfoDTO saveContactInfo(ContactInfoRequestDTO requestDTO) {
        if(Objects.nonNull(requestDTO.getEmail())
                && contactInfoRepo.existsByEmail(requestDTO.getEmail())){
            throw new BadRequestException(
              messageResolver.resolve("contact.email.duplicate",requestDTO.getEmail())
            );
        }

        ContactInfo contactInfo = contactInfoMapper.convertFromContactInfoRequestDtoToContactInfo(requestDTO);

        return contactInfoMapper.convertFromContactInfoToContactInfoDto(
                contactInfoRepo.save(contactInfo)
        );
    }

    @CacheEvict(value = "contactInfos", allEntries = true)
    @Transactional
    @Override
    public void deleteContactInfo(Long id) {
        ContactInfo contactInfo = findContactInfoOrThrow(id);

        contactInfoRepo.delete(contactInfo);
    }

    private ContactInfo findContactInfoOrThrow(Long id){
        return contactInfoRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("contact.not.found",id)
                )
        );
    }
}
