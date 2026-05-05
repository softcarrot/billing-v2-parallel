package org.billing_v2.controller;

import org.billing_v2.service.Service;
import org.springframework.beans.factory.annotation.Autowired;

@org.springframework.stereotype.Controller("invoiceDetailController")
public class InvoiceDetailController {
    @Autowired private Service service;


}
