package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ContactInfoDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ContactInfoRequestDTO;

import java.util.List;

// Contact entries are write-once: create, read and delete only (no update in the task).
public interface ContactInfoService {

    List<ContactInfoDTO> getAllContactInfos();

    ContactInfoDTO getContactInfoById(Long id);

    ContactInfoDTO saveContactInfo(ContactInfoRequestDTO requestDTO);

    void deleteContactInfo(Long id);
}
