package com.example.fromproject;

public class UserModel {

    String fristname,lastname,gmail,number,hottub,postcode,where_delivary,prefer, happen,quote,time,option ;


    public UserModel() {




    }

    public UserModel(String fristname, String gmail, String number, String hottub, String postcode,
                     String where_delivary, String prefer
                     ,String time,String option ) {
        this.fristname = fristname;

        this.gmail = gmail;
        this.number = number;
        this.hottub = hottub;
        this.postcode = postcode;
        this.where_delivary = where_delivary;
        this.prefer = prefer;
        this.time = time;
        this.option  = option ;
    }



    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getFristname() {
        return fristname;
    }

    public void setFristname(String fristname) {
        this.fristname = fristname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getGmail() {
        return gmail;
    }

    public void setGmail(String gmail) {
        this.gmail = gmail;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getHottub() {
        return hottub;
    }

    public void setHottub(String hottub) {
        this.hottub = hottub;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getWhere_delivary() {
        return where_delivary;
    }

    public void setWhere_delivary(String where_delivary) {
        this.where_delivary = where_delivary;
    }

    public String getPrefer() {
        return prefer;
    }

    public void setPrefer(String prefer) {
        this.prefer = prefer;
    }

    public String getHappen() {
        return happen;
    }

    public void setHappen(String happen) {
        this.happen = happen;
    }

    public String getQuote() {
        return quote;
    }

    public void setQuote(String quote) {
        this.quote = quote;
    }







}

