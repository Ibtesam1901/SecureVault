package com.example.wallet.utils;

public class Constants {
    public static final String DATABASE_NAME = "secure_vault_db";

    // Categories
    public static final String CATEGORY_ALL = "All";
    public static final String CATEGORY_LOGINS = "Logins";
    public static final String CATEGORY_EMAIL = "Email";
    public static final String CATEGORY_GOV_ID = "Government ID";
    public static final String CATEGORY_BANK_CARDS = "Bank & Cards";
    public static final String CATEGORY_SECURE_NOTES = "Secure Notes";

    // Intent Extras
    public static final String EXTRA_ITEM_ID = "extra_item_id";
    public static final String EXTRA_CATEGORY = "extra_category";

    // Government ID Types
    public static final String[] GOV_ID_TYPES = {
            "Aadhaar", "PAN", "Passport", "Driving License", "Voter ID"
    };
}
