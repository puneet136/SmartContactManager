package com.smart.controller;

import java.security.Principal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactRepository contactrepository;

    //method for adding common data to response
    @ModelAttribute
    public void addCommonData(Model model, Principal principal) {
        String userName = principal.getName();
        System.out.println("UserName: " + userName);

        User user = userRepository.getUserByUserName(userName);
        model.addAttribute("user", user);
    }

    //DashBoard Home
    @RequestMapping("/index")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("title", "User DashBoard");
        return "normal/user_dashboard";
    }

    //Handler For Add Contact Page
    @GetMapping("/add-contact")
    public String openAddContact(Model model) {
        model.addAttribute("title", "Add Contact");
        model.addAttribute("contact", new Contact());

        return "normal/add_contact_form";
    }

    //Processing Add-Contact Form
    @PostMapping("/process-contact")
    public String processForm(@ModelAttribute Contact contact, Principal principal, HttpSession session) {
        try {
            String name = principal.getName();
            User user = this.userRepository.getUserByUserName(name);
            contact.setUser(user);
            user.getContacts().add(contact);
            this.userRepository.save(user);

            System.out.println("Data" + contact);
            System.out.println("Added To the Data Base");
            session.setAttribute("message ", new Message("Your Contact is Added...!!", "success"));
        } catch (Exception e) {
            System.out.println("Error" + e.getMessage());
            session.setAttribute("message ", new Message("Something Went Wrong...!! , Try Again", "danger"));

        }
        return "normal/add_contact_form";
    }

    //show contacts Handler
    //per page contacts 2[n]
    //current page = 0[page]
    @GetMapping("/show-contacts/{page}")
    public String showContacts(@PathVariable("page") Integer page, Model m, Principal principal) {
        m.addAttribute("title", "Show User Contacts");

        //Content to send user data
        String name = principal.getName();
        User user = this.userRepository.getUserByUserName(name);

        Pageable pageable = (Pageable) PageRequest.of(page, 2);

        Page<Contact> contacts = this.contactrepository.findContactsByUser(user.getId(), pageable);
        m.addAttribute("contacts", contacts);
        m.addAttribute("currentPage", page);

        m.addAttribute("totalPages", contacts.getTotalPages());

        return "normal/show_contacts";
    }

    //Showing Specific Contact Detail
    @RequestMapping("/{cId}/contact")
    public String showContactDetail(@PathVariable("cId") Integer cId, Model model) {
        System.out.println("cId" + cId);
        Optional<Contact> contactOptional = this.contactrepository.findById(cId);
        Contact contact = contactOptional.get();
        model.addAttribute("contact", contact);
        return "normal/contact_detail";
    }

    //Delete Contact Handler
    @GetMapping("/delete/{cid}")
    public String deleteContact(@PathVariable("cid") Integer cId, Model model, HttpSession session) {
        Contact contact = this.contactrepository.findById(cId).get();

        System.out.println("Contact" + contact.getcId());

        //Unlink from contact due to cascading with the contact database
        contact.setUser(null);
        this.contactrepository.delete(contact);
        System.out.println("Deleted Successfully...!!");
        session.setAttribute("message", new Message("Contact Deleted SuccessFulyy...!!", "success"));
        return "redirect:/user/show-contacts/0";
    }

    //Open Update Form Handler
    @PostMapping("/update-contact/{cid}")
    public String updateForm(@PathVariable("cid") Integer cid, Model m) {
        m.addAttribute("title", "Update Contact");
        Contact contact = this.contactrepository.findById(cid).get();
        m.addAttribute("contact", contact);
        return "normal/update_form";
    }

    //Update Contact Handler
    @PostMapping("/process-update")
    public String updateHandler(@ModelAttribute Contact contact, HttpSession session, Principal principal, Model model) {
        try {
            User user = this.userRepository.getUserByUserName(principal.getName());

            Contact oldContact = this.contactrepository.findById(contact.getcId()).get();

            // Update fields manually to preserve existing fields like image (optional)
            oldContact.setName(contact.getName());
            oldContact.setSecondName(contact.getSecondName());
            oldContact.setEmail(contact.getEmail());
            oldContact.setPhone(contact.getPhone());
            oldContact.setWork(contact.getWork());
            oldContact.setDescription(contact.getDescription());
            // You can handle image update separately if needed

            oldContact.setUser(user);

            this.contactrepository.save(oldContact);

            session.setAttribute("message", new Message("Contact updated successfully!", "success"));

            model.addAttribute("contact", oldContact);  // ✅ pass the contact to template
            return "normal/contact_detail";

        } catch (Exception e) {
            session.setAttribute("message", new Message("Something went wrong", "danger"));
            return "normal/update_form"; // redirect back to update form
        }
    }

    //Your Profile Handler
    @GetMapping("/profile")
    public String yourProfile(Model model){
        model.addAttribute("title" , "Profile Page");
        return "normal/profile";
    }

}
