package com.scm.service;

import com.scm.entity.Contacts;
import com.scm.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ContactsService {

    Contacts save(Contacts contacts);

    Contacts update(Contacts contacts);

    List<Contacts> getAll();

    Contacts getContactsById(String id);

    void deleteContact(String id);

    Page<Contacts> searchByName(String name , int size , int page , String sortField , String direction , User user);

    Page<Contacts> searchByEmail(String email , int size , int page , String sortField , String direction , User user);

    Page<Contacts> searchByPhone(String phoneNumber , int size , int page , String sortField , String direction , User user);

    List<Contacts> getContactsForUser(String userId);

    Page<Contacts> getByUser(User user , int page , int size ,String sortField , String direction);

    Page<Contacts> getFavouritesByUser(User user ,int page , int size , String sortField , String direction);


}
