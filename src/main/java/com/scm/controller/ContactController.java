package com.scm.controller;

import com.scm.DTO.ContactsForm;
import com.scm.DTO.ContactsSearchForm;
import com.scm.DTO.MessageForm;
import com.scm.entity.Contacts;
import com.scm.entity.User;
import com.scm.helper.LoggedInUserInfo;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.service.ContactsService;
import com.scm.service.EmailService;
import com.scm.service.ImageService;
import com.scm.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/user/contacts")
@Slf4j
public class ContactController {

    private final ContactsService contactsService;
    private final UserService userService;
    private final ImageService imageService;
    private final EmailService emailService;

    @Autowired
    public ContactController(ContactsService contactsService, UserService userService, ImageService imageService, EmailService emailService) {
        this.contactsService = contactsService;
        this.userService = userService;
        this.imageService = imageService;
        this.emailService = emailService;
    }

    @RequestMapping("/add")
    public String addContact( Model model){
        ContactsForm contactsForm = new ContactsForm();
        model.addAttribute("contactsForm", contactsForm);

        return "user/add_contact";
    }

    @PostMapping("/add")
    public String saveContact(@Valid @ModelAttribute ContactsForm contactsForm , BindingResult bindingResult, Authentication authentication , HttpSession httpSession){
        log.info("Contact details entered : {}",contactsForm);
        log.info("file info {}" , contactsForm.getPicture().getOriginalFilename());

        if (bindingResult.hasErrors()){
            httpSession.setAttribute("message", Message.builder().content("Please correct the following errors").type(MessageType.red).build());
            return "user/add_contact";
        }

        String fileURL="NA";
        if (!contactsForm.getPicture().getOriginalFilename().isBlank()){
            fileURL=imageService.uploadImage(contactsForm.getPicture());
        }



        Contacts contacts = new Contacts();
        contacts.setName(contactsForm.getName());
        contacts.setEmail(contactsForm.getEmail());
        contacts.setAddress(contactsForm.getAddress());
        contacts.setFavorite(contactsForm.isFavorite());
        contacts.setPhoneNumber(contactsForm.getPhoneNumber());
        contacts.setWebsiteLink(contactsForm.getWebsiteLink());
        contacts.setDescription(contactsForm.getDescription());
        contacts.setSocialLink(contactsForm.getSocialLink());

        String userName= LoggedInUserInfo.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(userName);
        contacts.setUser(user);
        contacts.setPicture(fileURL);

        contactsService.save(contacts);
        httpSession.setAttribute("message", Message.builder().content("Contact Saved!").type(MessageType.green).build());
        return "redirect:/user/contacts/add";

    }

    @RequestMapping("/all")
    public String viewContacts(@RequestParam (defaultValue = "0") int page ,
                               @RequestParam (defaultValue = "5") int size ,
                               @RequestParam (defaultValue = "name") String sortField ,
                               @RequestParam (defaultValue = "asc") String direction,
                               Authentication authentication ,
                               Model model){

        String username = LoggedInUserInfo.getEmailOfLoggedInUser(authentication);

        User user = userService.getUserByEmail(username);

        Page<Contacts> contacts = contactsService.getByUser(user , page , size , sortField , direction);

        model.addAttribute("contactsSearchForm",new ContactsSearchForm());
        model.addAttribute("contacts" , contacts);
        return "user/contacts";
    }

    @RequestMapping("/favourites")
    public String viewFavouriteContacts(@RequestParam (defaultValue = "0") int page ,
                               @RequestParam (defaultValue = "5") int size ,
                               @RequestParam (defaultValue = "name") String sortField ,
                               @RequestParam (defaultValue = "asc") String direction,
                               Authentication authentication ,
                               Model model){

        String username = LoggedInUserInfo.getEmailOfLoggedInUser(authentication);

        User user = userService.getUserByEmail(username);

        Page<Contacts> contacts = contactsService.getFavouritesByUser(user , page , size , sortField , direction);

        model.addAttribute("contactsSearchForm",new ContactsSearchForm());
        model.addAttribute("contacts" , contacts);
        return "user/contacts_favourites";
    }

    @RequestMapping("/search")
    public String searchHandler(@ModelAttribute ContactsSearchForm contactsSearchForm,
                                @RequestParam (defaultValue = "0") int page ,
                                @RequestParam (defaultValue = "5") int size ,
                                @RequestParam (defaultValue = "name") String sortField ,
                                @RequestParam (defaultValue = "asc") String direction ,
                                Model model ,
                                Authentication authentication){


        String username = LoggedInUserInfo.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(username);


        Page<Contacts> contacts = null;
        String field = contactsSearchForm.getField();
        String keyword = contactsSearchForm.getKeyword();

         if (field.equalsIgnoreCase("email")){
            contacts=contactsService.searchByEmail(keyword, size, page , sortField,direction,user);
        } else if (field.equalsIgnoreCase("phoneNumber")) {
            contacts=contactsService.searchByPhone(keyword, size, page , sortField,direction,user);
        } else {
             contacts=contactsService.searchByName(keyword, size, page , sortField,direction,user);
        }

        List<Contacts> content = contacts.getContent();
        content.forEach(x -> log.info(x.getName().toString()));

        model.addAttribute("contactsSearchForm" , contactsSearchForm);
        model.addAttribute("contacts", contacts);

        return "user/search";
    }



    @RequestMapping("/delete/{contactId}")
    public String deleteContact(
            @PathVariable("contactId") String contactId,
            HttpSession session) {
        contactsService.deleteContact(contactId);
        session.setAttribute("message",
                Message.builder()
                        .content("Contact deleted successfully !! ")
                        .type(MessageType.green)
                        .build()
        );

        return "redirect:/user/contacts/all";
    }


    @GetMapping("/view/{contactId}")
    public String updateContactView(@PathVariable String contactId , Model model){

        Contacts contact = contactsService.getContactsById(contactId);

        ContactsForm contactsForm = new ContactsForm();
        contactsForm.setName(contact.getName());
        contactsForm.setEmail(contact.getEmail());
        contactsForm.setAddress(contact.getAddress());
        contactsForm.setFavorite(contact.isFavorite());
        contactsForm.setDescription(contact.getDescription());
        contactsForm.setImageName(contact.getPicture());
//        contactsForm.getPicture(contact.getPicture())
        contactsForm.setPhoneNumber(contact.getPhoneNumber());
        contactsForm.setWebsiteLink(contact.getWebsiteLink());
        contactsForm.setSocialLink(contact.getSocialLink());



        model.addAttribute("contactsForm" , contactsForm);

        model.addAttribute("contactId" , contactId);
        return "user/update_contact_view";

    }

    @PostMapping("/update/{contactId}")
    public String updateContact(@PathVariable String contactId , @Valid @ModelAttribute ContactsForm contactsForm , BindingResult bindingResult , Authentication authentication ,  HttpSession httpSession){

        if (bindingResult.hasErrors()){
            httpSession.setAttribute("message", Message.builder().content("Please correct the following errors").type(MessageType.red).build());
            return "user/update_contact_view";
        }

        Contacts updatedContact = contactsService.getContactsById(contactId);

        updatedContact.setId(contactId);
        updatedContact.setName(contactsForm.getName());
        updatedContact.setEmail(contactsForm.getEmail());
        updatedContact.setAddress(contactsForm.getAddress());
        updatedContact.setFavorite(contactsForm.isFavorite());
        updatedContact.setPhoneNumber(contactsForm.getPhoneNumber());
        updatedContact.setWebsiteLink(contactsForm.getWebsiteLink());
        updatedContact.setDescription(contactsForm.getDescription());
        updatedContact.setSocialLink(contactsForm.getSocialLink());

        String fileURL=contactsForm.getPicture().toString();
        if (!contactsForm.getPicture().getOriginalFilename().isBlank()){
            fileURL=imageService.uploadImage(contactsForm.getPicture());
        }else {
            fileURL=updatedContact.getPicture();
        }
        updatedContact.setPicture(fileURL);

        String userName= LoggedInUserInfo.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(userName);
        updatedContact.setUser(user);

        contactsService.update(updatedContact);

        httpSession.setAttribute("message" , Message.builder().content("Contact Updated!").type(MessageType.green).build());
        return "redirect:/user/contacts/view/"+contactId;
    }


    @GetMapping("/message/{contactId}")
    public String sendMessageView(@PathVariable String contactId , Model model){

        Contacts contacts = contactsService.getContactsById(contactId);

        MessageForm messageForm = new MessageForm();

        messageForm.setEmail(contacts.getEmail());

        model.addAttribute("contactName" , contacts.getName());

        model.addAttribute("email" , contacts.getEmail());

        model.addAttribute("messageForm" , messageForm);

        return "user/direct_message_view";
    }

    @PostMapping("/email/{contactId}")
    public String sendMessage (@PathVariable String contactId , @Valid @ModelAttribute MessageForm messageForm , BindingResult bindingResult ,  HttpSession httpSession , Model model){

        if (bindingResult.hasErrors()){
            httpSession.setAttribute("message", Message.builder().content("Please correct the following errors").type(MessageType.red).build());
            System.out.println(bindingResult.getFieldError().getField());
            return "user/direct_message_view";
        }

        Contacts contacts = contactsService.getContactsById(contactId);

        String receiver = contacts.getEmail();
        String subject = messageForm.getSubject();
        String message = messageForm.getMessage();

        emailService.sendEmail(receiver,subject,message);

        httpSession.setAttribute("message" , Message.builder().content("Email Sent!").type(MessageType.green).build());
        model.addAttribute("messageForm" , messageForm);
        model.addAttribute("contactName" , contacts.getName());

        model.addAttribute("email" , contacts.getEmail());
        return "user/direct_message_view";

    }

    @GetMapping("/direct_message")
    public String dmView(Authentication authentication , Model model){

        String username = LoggedInUserInfo.getEmailOfLoggedInUser(authentication);

        User user = userService.getUserByEmail(username);

        List<Contacts> contactsForUser = contactsService.getContactsForUser(user.getUserId());

        model.addAttribute("contacts" , contactsForUser);

        return "user/message.html";
    }
}
