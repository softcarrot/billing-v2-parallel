package org.billing_v2.logic;

public class Constants {
    public static final String USER_SESSION = "userSession";
    public static final String USER_TO_LOGIN = "userToLogin";
    public static final String INVOICE = "invoice";
    public static final String INVOICE_LIST = "invoices";
    public static final String CLIENT_NEW = "clientNew";
    public static final String CLIENT_LIST = "clientList";
    public static final String CLIENT_EDIT = "clientEdit";
    public static final String PRODUCT_NEW = "productNew";
    public static final String PRODUCT_LIST = "productList";
    public static final String PRODUCT_EDIT = "productEdit";
    public static final String USER_EDIT = "userEdit";
    public static final String SUPPLIER_LIST = "supplierList";
    public static final String SUPPLIER_NEW = "supplierNew";
    public static final String CLIENT_SEARCH_RESPONSE = "clientSearchResponse";
    public static final String PRODUCT_SEARCH_RESPONSE = "productSearchResponse";
    public static final String SUPPLIER_TYPE = "PRO";
    public static final String ADMIN_TYPE = "ADM";

    // Error codes...
    public static final Oopsie ERROR_CONNECTION = new Oopsie(1);
    public static final Oopsie ERROR_AUTHENTICATION = new Oopsie(2);
    public static final Oopsie ERROR_FILE_NOT_FOUND = new Oopsie(3);
    public static final Oopsie ERROR_EMPTY_SUPPLIER_LIST = new Oopsie(4);
    public static final Oopsie ERROR_EMPTY_PRODUCT_LIST = new Oopsie(5);
    public static final Oopsie ERROR_EMPTY_CLIENT_LIST = new Oopsie(6);
    public static final Oopsie ERROR_INVOICE_NO_CLIENT = new Oopsie(7);
    public static final Oopsie ERROR_LINKED_PRODUCT = new Oopsie(8);
    public static final Oopsie ERROR_DISPLAYING_LIST = new Oopsie(9);
    public static final Oopsie ERROR_UNEDITED= new Oopsie(10);
    public static final Oopsie ERROR_DELETE=new Oopsie(11);
    public static final Oopsie ERROR_READ=new Oopsie(12);
    public static final Oopsie ERROR_SAVE_INVOICE=new Oopsie(13);
    public static final Oopsie ERROR_INACTIVE_SUPPLIER=new Oopsie(14);
    public static final Oopsie ERROR_SAVE_PRODUCT=new Oopsie(15);
    public static final Oopsie ERROR_SAVE_SUPPLIER=new Oopsie(16);
    public static final Oopsie ERROR_BASIC=new Oopsie(17);

}

