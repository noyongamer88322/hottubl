package com.example.earning.Model;

public class ProfileModel {

    private String name,phone,image;
    private int spins;
    private int coins;



    public ProfileModel() {


    }

    public ProfileModel(String name, String phone, String image, int coins,int spins) {
        this.name = name;
        this.phone = phone;
        this.image = image;
        this.coins = coins;
        this.spins = spins;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return phone;
    }

    public void setEmail(String email) {
        this.phone = email;
    }


    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getSpins() {
        return spins;
    }

    public void setSpins(int spins) {
        this.spins = spins;
    }


}
