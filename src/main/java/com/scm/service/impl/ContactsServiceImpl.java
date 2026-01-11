package com.scm.service.impl;

import com.scm.entity.Contacts;
import com.scm.entity.User;
import com.scm.exception.ResourceNotFoundException;
import com.scm.repository.ContactsRepository;
import com.scm.service.ContactsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContactsServiceImpl implements ContactsService {

    private final ContactsRepository contactsRepository;

    @Autowired
    public ContactsServiceImpl(ContactsRepository contactsRepository) {
        this.contactsRepository = contactsRepository;
    }

    @Override
    public Contacts save(Contacts contacts) {
        String contactId= UUID.randomUUID().toString();
        contacts.setId(contactId);
        return contactsRepository.save(contacts);
    }

    @Override
    public Contacts update(Contacts updatedContact) {

        Contacts existingContact = contactsRepository.findById(updatedContact.getId()).orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
        existingContact.setName(updatedContact.getName());
        existingContact.setEmail(updatedContact.getEmail());
        existingContact.setPhoneNumber(updatedContact.getPhoneNumber());
        existingContact.setAddress(updatedContact.getAddress());
        existingContact.setDescription(updatedContact.getDescription());
        existingContact.setFavorite(updatedContact.isFavorite());
        existingContact.setPicture(updatedContact.getPicture());

        existingContact.setWebsiteLink(updatedContact.getWebsiteLink());
        existingContact.setSocialLink(updatedContact.getSocialLink());

        return contactsRepository.save(existingContact);
    }

    @Override
    public List<Contacts> getAll() {
        return contactsRepository.findAll();
    }

    @Override
    public Contacts getContactsById(String id) {

        return contactsRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Contact not found with given id "+id));
    }

    @Override
    public void deleteContact(String id) {
        Contacts contacts = getContactsById(id);
        contactsRepository.deleteById(contacts.getId());
    }

    @Override
    public Page<Contacts> searchByName(String name, int size, int page, String sortField, String direction , User user) {

        Sort sort = direction.equals("desc") ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(page,size,sort);
        return contactsRepository.findByUserAndNameContainingIgnoreCase(user, name, pageable);

    }

    @Override
    public Page<Contacts> searchByEmail(String email, int size, int page, String sortField, String direction , User user) {

        Sort sort = direction.equals("desc") ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(page,size,sort);
        return contactsRepository.findByUserAndEmailContainingIgnoreCase(user , email, pageable);
    }

    @Override
    public Page<Contacts> searchByPhone(String phoneNumber, int size, int page, String sortField, String direction , User user) {

        Sort sort = direction.equals("desc") ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(page,size,sort);
        return contactsRepository.findByUserAndPhoneNumberContaining(user, phoneNumber, pageable);
    }

    @Override
    public List<Contacts> getContactsForUser(String userId) {

        return contactsRepository.findByUserId(userId);
    }

    @Override
    public Page<Contacts> getByUser(User user ,int page , int size , String sortField , String direction) {

        Sort sort = direction.equals("desc") ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(page,size,sort);
        return contactsRepository.findByUser(user , pageable);
    }

    @Override
    public Page<Contacts> getFavouritesByUser(User user ,int page , int size , String sortField , String direction) {

        Sort sort = direction.equals("desc") ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(page,size,sort);
        return contactsRepository.findByUserAndFavoriteTrue(user , pageable);
    }



}
