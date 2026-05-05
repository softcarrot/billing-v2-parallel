package org.billing_v2.controller;

import jakarta.servlet.http.HttpSession;
import org.billing_v2.entities.User;
import org.billing_v2.logic.Constants;
import org.billing_v2.service.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.Optional;

@org.springframework.stereotype.Controller("loginController")
@SessionAttributes({Constants.USER_TO_LOGIN})
public class LoginController {
    @ModelAttribute(Constants.USER_TO_LOGIN)public User userToLogin() {return new User();}
    @Autowired private Service service;
    @GetMapping("/start")
    public String start(Model model){

        return "/site/login/view";
    }
    @PostMapping("/loginC/login")
    public String login(@ModelAttribute(Constants.USER_TO_LOGIN)User user, HttpSession session, Model model){
        Optional<User> response=service.checkUserToLogin(user.getName(),user.getPassword());
        if(response.isPresent()) {
            User checkUser=response.get();
            if(checkUser.getState()){
                session.setAttribute(Constants.USER_SESSION,checkUser);
                switch (response.get().getRole()){
                    case Constants.SUPPLIER_TYPE: return "redirect:/invoiceC/create";
                    case Constants.ADMIN_TYPE: return "redirect:/userC/list";
                    default: return "redirect:/start";
                }
            }else{
                model.addAttribute("error", Constants.ERROR_INACTIVE_SUPPLIER);
                return "site/error/view";
            }

        } else {
            model.addAttribute("error",Constants.ERROR_AUTHENTICATION);
            return "site/error/view";
        }
    }
    @GetMapping("/loginC/logout")
    public String logout(HttpSession httpSession){
        httpSession.invalidate();
        return "redirect:/start";
    }
}
