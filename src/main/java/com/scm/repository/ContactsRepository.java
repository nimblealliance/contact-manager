package com.scm.repository;

import com.scm.entity.Contacts;
import com.scm.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactsRepository extends JpaRepository<Contacts , String> {
    @Override
    void deleteById(String s);

    Page<Contacts> findByUser(User user , Pageable pageable);

    @Query("select c from Contacts c where c.user.userId = :userId ")
    List<Contacts> findByUserId(@Param("userId") String userId);

    Page<Contacts> findByUserAndNameContainingIgnoreCase(User user , String name, Pageable pageable);

    Page<Contacts> findByUserAndEmailContainingIgnoreCase(User user , String email , Pageable pageable);

    Page<Contacts> findByUserAndPhoneNumberContaining(User user , String phoneNumber, Pageable pageable);

    Page<Contacts> findByUserAndFavoriteTrue(User user , Pageable pageable);


}
