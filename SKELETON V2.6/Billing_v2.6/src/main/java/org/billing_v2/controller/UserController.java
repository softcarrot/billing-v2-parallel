package org.billing_v2.controller;

import jakarta.servlet.http.HttpSession;
import org.billing_v2.entities.User;
import org.billing_v2.logic.Constants;
import org.billing_v2.service.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


@org.springframework.stereotype.Controller("userController")
@SessionAttributes({Constants.USER_EDIT,Constants.SUPPLIER_LIST,Constants.SUPPLIER_NEW})
public class UserController {
    @ModelAttribute(Constants.USER_EDIT)public User userEdit(){return new User();}
    @ModelAttribute(Constants.SUPPLIER_LIST) public List<User> supplierList() {return new ArrayList<>();}
    @ModelAttribute(Constants.SUPPLIER_NEW)public User supplierNew(){return new User();}
    @Autowired private Service service;

    @GetMapping("/userC/profile")
    public String profile(Model model,HttpSession session){
        model.addAttribute(Constants.USER_EDIT,session.getAttribute(Constants.USER_SESSION));
        return "site/user/edit";
    }
    @GetMapping("/userC/list")
    public String list(Model model){
        try{
            List<User> response = service.findAllSupplier();
            model.addAttribute(Constants.SUPPLIER_LIST,response);
            return "site/supplier/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_DISPLAYING_LIST);
            return "site/error/view";
        }
    }
    @PostMapping("/userC/edit")
    public String edit(@ModelAttribute("userEdit") User modifiedUser, HttpSession session, Model model) {
        try{
            User userSession=(User)session.getAttribute(Constants.USER_SESSION);
            modifiedUser.setUserId(userSession.getUserId());
            String userRole="NOT-ROLE";
            switch (userSession.getRole()){
                case Constants.SUPPLIER_TYPE: userRole= Constants.SUPPLIER_TYPE;break;
                case Constants.ADMIN_TYPE: userRole= Constants.ADMIN_TYPE;break;
            }
            modifiedUser.setRole(userRole);
            service.update(modifiedUser);
            // Actualiza el usuario en la session...
            session.setAttribute(Constants.USER_SESSION, modifiedUser);
            if(userRole.equals(Constants.SUPPLIER_TYPE)) return "redirect:/invoiceC/create";
            else return "redirect:/userC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_UNEDITED);
            return "site/error/view";
        }
    }
    @GetMapping("/invoiceC/delete")
    public String delete(@RequestParam("supplier_id") int supplierId,Model model){
        try{
            service.delete(service.readUser(supplierId));
            return "redirect:/userC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_DELETE);
            return "site/error/view";
        }
    }
    @GetMapping("/userC/create")
    public String create(Model model) {
        model.addAttribute(Constants.SUPPLIER_NEW,new User());
        return "site/supplier/create";
    }
    @PostMapping("/userC/saveNewSupplier")
    public String saveNewSupplier(User newSupplier,HttpSession session,Model model){
        try{
            User userSession=(User)session.getAttribute(Constants.USER_SESSION);
            newSupplier.setRole(Constants.SUPPLIER_TYPE); // Solo se crean proveedores...
            if(userSession!=null){
                // positive state...
                newSupplier.setState(true);
                service.create(newSupplier);
                switch (userSession.getRole()){
                    case Constants.SUPPLIER_TYPE: return "redirect:/start";
                    case Constants.ADMIN_TYPE: return "redirect:/userC/list";
                    default: return "redirect:/start";
                }
            }else{

                // negative state...
                newSupplier.setState(false);
                service.create(newSupplier);
                return "redirect:/start";
            }
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_SAVE_SUPPLIER);
            return "site/error/view";
        }

    }
    @PostMapping("/userC/activate")
    public String activate(@RequestParam("supplier_id") int supplierId){
        service.activate(supplierId);
        return "redirect:/userC/list";
    }
    @PostMapping("/userC/deactivate")
    public String deactivate(@RequestParam("supplier_id") int supplierId){
        service.deactivate(supplierId);
        return "redirect:/userC/list";
    }

}
