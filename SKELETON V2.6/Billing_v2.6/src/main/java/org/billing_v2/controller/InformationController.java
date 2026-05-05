package org.billing_v2.controller;

import org.springframework.web.bind.annotation.GetMapping;

@org.springframework.stereotype.Controller("informationController")
public class InformationController {
    @GetMapping("/informationC/show")
    public String show(){
        return "/site/information/view";
    }
}
