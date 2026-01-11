package com.scm.controller;


import com.scm.entity.Contacts;
import com.scm.service.ContactsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {


    private final ContactsService contactsService;

    @Autowired
    public ApiController(ContactsService contactsService) {
        this.contactsService = contactsService;
    }

    @GetMapping("/contacts/{contactId}")
    public Contacts getContact(@PathVariable String contactId){
        return contactsService.getContactsById(contactId);
    }


}
