package com.restauranttablereservationapi.restaurantmanagementsystem.controller;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ContactInfoDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ContactInfoRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ContactInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Routes: GET /contacts, GET /contacts/{id}, POST /contacts (201),
// DELETE /contacts?id= (204). No PUT: entries are not editable.
@Validated
@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactInfoController {

    private final ContactInfoService contactInfoService;

    @GetMapping
    public ResponseEntity<List<ContactInfoDTO>> getAllContactInfos() {
        return ResponseEntity.ok(contactInfoService.getAllContactInfos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactInfoDTO> getContactInfoById(@PathVariable Long id) {
        return ResponseEntity.ok(contactInfoService.getContactInfoById(id));
    }

    @PostMapping
    public ResponseEntity<ContactInfoDTO> saveContactInfo(@Valid @RequestBody ContactInfoRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactInfoService.saveContactInfo(requestDTO));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteContactInfo(@RequestParam Long id) {
        contactInfoService.deleteContactInfo(id);
        return ResponseEntity.noContent().build();
    }
}
